package xiaozhi.modules.knowledge.dao;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import xiaozhi.common.dao.BaseDao;
import xiaozhi.modules.knowledge.entity.AgentKnowledgeEntity;

/**
 * Agent knowledge binding DAO.
 */
@Mapper
public interface AgentKnowledgeDao extends BaseDao<AgentKnowledgeEntity> {

    /**
     * Get enabled bindings for an agent, including template-inherited bindings.
     * Template bindings apply when the agent's agent_code matches the template's agent_code.
     */
    @Select("SELECT ak.* FROM cb_agent_knowledge ak " +
            "WHERE ak.enabled = 1 " +
            "AND (ak.agent_id = #{agentId} " +
            "     OR (ak.template_id IS NOT NULL " +
            "         AND ak.template_id IN (SELECT t.id FROM ai_agent_template t " +
            "                              WHERE t.agent_code = (SELECT a.agent_code FROM ai_agent a WHERE a.id = #{agentId}))) " +
            ") " +
            "ORDER BY ak.always_inject DESC, ak.priority DESC, ak.created_at ASC")
    List<AgentKnowledgeEntity> findEnabledByAgentId(@Param("agentId") String agentId);

    /**
     * Get approved wiki page IDs bound to an agent (direct + template-inherited).
     */
    @Select("SELECT ak.source_id FROM cb_agent_knowledge ak " +
            "WHERE ak.enabled = 1 AND ak.source_type = 'wiki_page' " +
            "AND (ak.agent_id = #{agentId} " +
            "     OR (ak.template_id IS NOT NULL " +
            "         AND ak.template_id IN (SELECT t.id FROM ai_agent_template t " +
            "                              WHERE t.agent_code = (SELECT a.agent_code FROM ai_agent a WHERE a.id = #{agentId}))))")
    List<String> findApprovedWikiPageIds(@Param("agentId") String agentId);
}