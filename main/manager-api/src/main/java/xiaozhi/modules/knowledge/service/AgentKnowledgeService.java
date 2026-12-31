package xiaozhi.modules.knowledge.service;

import java.util.List;

import xiaozhi.common.service.BaseService;
import xiaozhi.modules.knowledge.entity.AgentKnowledgeEntity;

/**
 * Agent knowledge binding service.
 */
public interface AgentKnowledgeService extends BaseService<AgentKnowledgeEntity> {

    /**
     * Get enabled bindings for an agent (direct + template-inherited).
     */
    List<AgentKnowledgeEntity> getEnabledBindings(String agentId);

    /**
     * Save or update binding.
     */
    void saveBinding(AgentKnowledgeEntity entity);

    /**
     * Delete binding.
     */
    void deleteBinding(String id);

    /**
     * Get approved wiki page IDs bound to an agent.
     */
    List<String> getApprovedWikiPageIds(String agentId);

    /**
     * Toggle binding enabled/disabled.
     */
    void toggleEnabled(String id, Integer enabled);
}