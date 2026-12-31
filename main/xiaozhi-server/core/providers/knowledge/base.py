"""
Knowledge provider base class for agent knowledge base (M1).

Provides pinned context injection and per-turn retrieval for agents.
Implements fail-open: if retrieval fails, conversation continues normally.
"""
from abc import ABC, abstractmethod
from typing import Dict, List, Optional

from config.logger import setup_logging

TAG = __name__
logger = setup_logging()


class KnowledgeProviderBase(ABC):
    """Base class for knowledge providers."""

    def __init__(self, config: Dict):
        self.config = config
        self.agent_id = None
        self.session_id = None
        self.pinned_content = []  # List of pinned context chunks
        self.retrieval_enabled = True

    def set_agent(self, agent_id: str, session_id: str):
        """Set agent and session context for this knowledge provider."""
        self.agent_id = agent_id
        self.session_id = session_id

    @abstractmethod
    async def load_pinned(self) -> str:
        """
        Load pinned context for the agent at session start.
        Returns formatted string with always_inject=1 content.
        """
        pass

    @abstractmethod
    async def retrieve(self, query: str, top_k: int = 4, min_score: float = 0.62) -> str:
        """
        Retrieve relevant knowledge for the query.
        Returns formatted string with citation.
        """
        pass

    @abstractmethod
    async def record_trace(self, query: str, strategy: str, result_ids: List[str],
                          top_score: Optional[float], injected_tokens: int,
                          fallback: bool, latency_ms: int):
        """Record retrieval trace for auditing."""
        pass

    def format_citation(self, source_type: str, source_id: str, title: str) -> str:
        """Format citation string for injected content."""
        return f"[{source_type}:{source_id}] {title}"

    def should_inject(self) -> bool:
        """Check if knowledge injection is enabled."""
        return self.retrieval_enabled and self.agent_id is not None