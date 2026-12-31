"""
Local knowledge provider using RAGFlow for retrieval.
Integrates with manager-api for agent knowledge bindings and wiki pages.
"""
import asyncio
import time
from typing import Dict, List, Optional

import requests

from config.logger import setup_logging
from core.providers.knowledge.base import KnowledgeProviderBase

TAG = __name__
logger = setup_logging()


class LocalKnowledgeProvider(KnowledgeProviderBase):
    """
    Local knowledge provider that fetches pinned and retrieved content
    from manager-api.
    """

    def __init__(self, config: Dict):
        super().__init__(config)
        self.manager_api_url = config.get("MANAGER_API_URL", "http://localhost:8002")
        self.ragflow_url = config.get("RAGFLOW_URL", "http://localhost:9380")
        self.timeout_ms = config.get("KNOWLEDGE_TIMEOUT_MS", 800)
        self.feature_enabled = config.get("CB_FEATURE_KNOWLEDGE", False)

    async def load_pinned(self) -> str:
        """
        Load pinned context for the agent at session start.
        Fetches from manager-api: GET /api/agent-knowledge/agent/{agentId}
        Filters for always_inject=1 and enabled=1.
        """
        if not self.feature_enabled or not self.agent_id:
            return ""

        try:
            url = f"{self.manager_api_url}/api/agent-knowledge/agent/{self.agent_id}"
            response = requests.get(url, timeout=self.timeout_ms / 1000)
            response.raise_for_status()

            bindings = response.json().get("data", [])

            # Filter for pinned bindings (always_inject=1)
            pinned = [b for b in bindings if b.get("alwaysInject") == 1 and b.get("enabled") == 1]

            if not pinned:
                return ""

            # For wiki_page bindings, fetch approved page content
            pinned_chunks = []
            for binding in pinned:
                source_type = binding.get("sourceType")
                source_id = binding.get("sourceId")

                if source_type == "wiki_page":
                    # Fetch page content from manager-api
                    page_url = f"{self.manager_api_url}/api/wiki-page/{source_id}"
                    page_resp = requests.get(page_url, timeout=self.timeout_ms / 1000)
                    page_resp.raise_for_status()
                    page = page_resp.json().get("data", {})

                    # Only inject if status is approved
                    if page.get("status") == "approved":
                        citation = self.format_citation("wiki", source_id, page.get("title", ""))
                        pinned_chunks.append(f"{citation}\n{page.get('bodyMd', '')}")

            if not pinned_chunks:
                return ""

            # Enforce token limit (pinned ≤600 tokens ≈ 2400 chars)
            full_text = "\n\n".join(pinned_chunks)
            if len(full_text) > 2400:
                full_text = full_text[:2400] + "..."

            return f"<knowledge>\n{full_text}\n</knowledge>"

        except Exception as e:
            # Fail-open: log error but don't crash
            logger.warning(f"Failed to load pinned knowledge for agent {self.agent_id}: {e}")
            return ""

    async def retrieve(self, query: str, top_k: int = 4, min_score: float = 0.62) -> str:
        """
        Retrieve relevant knowledge for the query.
        Uses RAGFlow for semantic search if configured, otherwise falls back to wiki search.
        """
        if not self.feature_enabled or not self.agent_id or not query:
            return ""

        start_time = time.time()
        result_ids = []
        top_score = None
        injected_tokens = 0
        fallback = False

        try:
            # Get agent bindings to determine which RAG datasets / wiki pages to search
            url = f"{self.manager_api_url}/api/agent-knowledge/agent/{self.agent_id}"
            response = requests.get(url, timeout=self.timeout_ms / 1000)
            response.raise_for_status()

            bindings = response.json().get("data", [])

            # Filter for retrieval bindings (always_inject=0, enabled=1)
            retrieval_bindings = [
                b for b in bindings
                if b.get("alwaysInject") == 0 and b.get("enabled") == 1
            ]

            if not retrieval_bindings:
                return ""

            # For now, implement wiki search via manager-api
            # RAGFlow integration would go here in production
            wiki_page_ids = []
            for binding in retrieval_bindings:
                if binding.get("sourceType") == "wiki_page":
                    wiki_page_ids.append(binding.get("sourceId"))

            if not wiki_page_ids:
                return ""

            # Search wiki pages (simple keyword match for now)
            # In production, this would use RAGFlow's semantic search
            search_results = []
            for page_id in wiki_page_ids:
                page_url = f"{self.manager_api_url}/api/wiki-page/{page_id}"
                page_resp = requests.get(page_url, timeout=self.timeout_ms / 1000)
                page_resp.raise_for_status()
                page = page_resp.json().get("data", {})

                # Only search approved pages
                if page.get("status") != "approved":
                    continue

                # Simple keyword match (placeholder for RAGFlow)
                body = page.get("bodyMd", "").lower()
                if query.lower() in body:
                    # Simple score based on match count
                    score = min(0.9, body.count(query.lower()) * 0.1 + 0.5)
                    if score >= min_score:
                        search_results.append({
                            "id": page_id,
                            "title": page.get("title", ""),
                            "content": page.get("bodyMd", ""),
                            "score": score
                        })

            # Sort by score and take top_k
            search_results.sort(key=lambda x: x["score"], reverse=True)
            search_results = search_results[:top_k]

            if not search_results:
                return ""

            # Format results with citation
            chunks = []
            for result in search_results:
                citation = self.format_citation("wiki", result["id"], result["title"])
                chunks.append(f"{citation}\n{result['content'][:500]}...")  # Truncate for token limit
                result_ids.append(result["id"])
                top_score = max(top_score or 0, result["score"])

            # Enforce token limit (retrieved ≤1200 tokens ≈ 4800 chars)
            full_text = "\n\n".join(chunks)
            if len(full_text) > 4800:
                full_text = full_text[:4800] + "..."

            injected_tokens = len(full_text) // 4  # Rough estimate: 4 chars per token

            # Record trace
            latency_ms = int((time.time() - start_time) * 1000)
            await self.record_trace(
                query=query,
                strategy="wiki",
                result_ids=result_ids,
                top_score=top_score,
                injected_tokens=injected_tokens,
                fallback=fallback,
                latency_ms=latency_ms
            )

            return f"<knowledge>\n{full_text}\n</knowledge>"

        except Exception as e:
            # Fail-open: log error but don't crash
            logger.warning(f"Knowledge retrieval failed for agent {self.agent_id}: {e}")

            # Record fallback trace
            latency_ms = int((time.time() - start_time) * 1000)
            await self.record_trace(
                query=query,
                strategy="fallback",
                result_ids=[],
                top_score=None,
                injected_tokens=0,
                fallback=True,
                latency_ms=latency_ms
            )

            return ""

    async def record_trace(self, query: str, strategy: str, result_ids: List[str],
                          top_score: Optional[float], injected_tokens: int,
                          fallback: bool, latency_ms: int):
        """Record retrieval trace to manager-api."""
        if not self.agent_id or not self.session_id:
            return

        try:
            trace_data = {
                "sessionId": self.session_id,
                "agentId": self.agent_id,
                "turnNo": 1,  # TODO: track turn number properly
                "query": query[:500],  # Truncate for storage
                "strategy": strategy,
                "resultIds": result_ids,
                "topScore": top_score,
                "injectedTokens": injected_tokens,
                "fallback": 1 if fallback else 0,
                "latencyMs": latency_ms
            }

            url = f"{self.manager_api_url}/api/knowledge-trace"
            # Note: We haven't created a POST endpoint for trace yet
            # This would be added in a future iteration
            # For now, just log it
            logger.info(f"Knowledge trace: {trace_data}")

        except Exception as e:
            logger.warning(f"Failed to record knowledge trace: {e}")