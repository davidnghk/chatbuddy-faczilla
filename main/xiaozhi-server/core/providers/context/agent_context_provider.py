"""
M2: Agent-Client Context Provider for xiaozhi-server.

Fetches client context projections from manager-api for bound agents.
Feature flag: cb.feature.context (default: false)

Agent-aware: sends agent-id, respects 800ms timeout, 5-minute cache, fail-open.
"""
import asyncio
import hashlib
import json
import time
from typing import Any, Dict, Optional

import httpx

from core.utils.logger import setup_logger

logger = setup_logger(__name__)


class AgentContextProvider:
    """
    Provides client context for agents bound to cases.

    Calls manager-api /api/cbcontext/agent/context/projection with agent-id.
    Returns projected context (≤400 tokens, no restricted fields).
    Fail-open: if API fails, returns empty context (agent behavior unchanged).
    """

    def __init__(self, config: Dict[str, Any]):
        """
        Initialize agent context provider.

        Args:
            config: Provider configuration from agent context_providers.
                Expected keys:
                - manager_api_url: Base URL for manager-api (e.g., "http://127.0.0.1:8003")
                - timeout: Request timeout in seconds (default: 0.8)
                - cache_ttl: Cache TTL in seconds (default: 300)
        """
        self.manager_api_url = config.get("manager_api_url", "http://127.0.0.1:8003")
        self.timeout = config.get("timeout", 0.8)
        self.cache_ttl = config.get("cache_ttl", 300)
        self._cache: Dict[str, tuple[Dict[str, Any], float]] = {}  # agent_id -> (projection, timestamp)

    async def retrieve(self, query: str, agent_id: str, session_id: Optional[str] = None) -> Dict[str, Any]:
        """
        Retrieve client context projection for an agent.

        Args:
            query: Not used (context is agent-based, not query-based)
            agent_id: Agent ID to fetch context for
            session_id: Optional session ID for tracing

        Returns:
            Dict with:
            - context: Projected context data (JSON string or dict)
            - version: Context version
            - token_count: Token count (≤400)
            - success: Whether projection succeeded
            - error: Error message if not successful
        """
        # Check cache first
        cache_key = agent_id
        cached = self._get_from_cache(cache_key)
        if cached is not None:
            logger.debug(f"Agent context cache hit for agent {agent_id}")
            return cached

        # Fetch from manager-api
        projection = await self._fetch_projection(agent_id, session_id)

        # Cache the result
        self._set_cache(cache_key, projection)

        return projection

    async def _fetch_projection(self, agent_id: str, session_id: Optional[str] = None) -> Dict[str, Any]:
        """
        Fetch projection from manager-api.

        Fails open: if API fails, returns empty context.
        """
        url = f"{self.manager_api_url}/api/cbcontext/agent/context/projection"
        params = {"agentId": agent_id}
        if session_id:
            params["sessionId"] = session_id

        try:
            async with httpx.AsyncClient(timeout=self.timeout) as client:
                response = await client.get(url, params=params)
                response.raise_for_status()

                data = response.json()
                if data.get("code") == 0:
                    result = data.get("data", {})
                    logger.info(
                        f"Fetched context projection for agent {agent_id}: "
                        f"success={result.get('success')}, tokens={result.get('tokenCount')}"
                    )
                    return result
                else:
                    logger.warning(f"Manager API returned error for agent {agent_id}: {data.get('msg')}")
                    return {
                        "success": False,
                        "error": f"API_ERROR: {data.get('msg')}",
                        "context": "",
                        "version": 0,
                        "token_count": 0,
                    }

        except httpx.TimeoutException:
            logger.warning(f"Timeout fetching context for agent {agent_id} (>{self.timeout}s)")
            return {
                "success": False,
                "error": "TIMEOUT",
                "context": "",
                "version": 0,
                "token_count": 0,
            }
        except httpx.RequestError as e:
            logger.warning(f"Request error fetching context for agent {agent_id}: {e}")
            return {
                "success": False,
                "error": f"REQUEST_ERROR: {str(e)}",
                "context": "",
                "version": 0,
                "token_count": 0,
            }
        except Exception as e:
            logger.error(f"Unexpected error fetching context for agent {agent_id}: {e}")
            return {
                "success": False,
                "error": f"UNEXPECTED_ERROR: {str(e)}",
                "context": "",
                "version": 0,
                "token_count": 0,
            }

    def _get_from_cache(self, agent_id: str) -> Optional[Dict[str, Any]]:
        """Get projection from cache if not expired."""
        if agent_id not in self._cache:
            return None

        projection, timestamp = self._cache[agent_id]
        if time.time() - timestamp > self.cache_ttl:
            # Cache expired
            del self._cache[agent_id]
            return None

        return projection

    def _set_cache(self, agent_id: str, projection: Dict[str, Any]) -> None:
        """Cache projection with timestamp."""
        self._cache[agent_id] = (projection, time.time())

    def clear_cache(self, agent_id: Optional[str] = None) -> None:
        """
        Clear cache for an agent or all agents.

        Args:
            agent_id: If provided, clear only this agent's cache. Otherwise clear all.
        """
        if agent_id:
            self._cache.pop(agent_id, None)
        else:
            self._cache.clear()