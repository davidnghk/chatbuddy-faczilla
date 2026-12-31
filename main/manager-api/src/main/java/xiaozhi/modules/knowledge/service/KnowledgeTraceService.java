package xiaozhi.modules.knowledge.service;

import xiaozhi.common.service.BaseService;
import xiaozhi.modules.knowledge.entity.KnowledgeTraceEntity;

/**
 * Knowledge retrieval trace service.
 */
public interface KnowledgeTraceService extends BaseService<KnowledgeTraceEntity> {

    /**
     * Record a retrieval trace.
     */
    void recordTrace(KnowledgeTraceEntity trace);

    /**
     * Get traces for a session.
     */
    java.util.List<KnowledgeTraceEntity> getSessionTraces(String sessionId);

    /**
     * Get traces for an agent.
     */
    java.util.List<KnowledgeTraceEntity> getAgentTraces(String agentId, Integer limit);
}