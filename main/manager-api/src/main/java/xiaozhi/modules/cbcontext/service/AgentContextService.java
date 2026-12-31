package xiaozhi.modules.cbcontext.service;

import xiaozhi.modules.cbcontext.dto.BindCaseRequest;
import xiaozhi.modules.cbcontext.dto.ProjectionResult;
import xiaozhi.modules.cbcontext.dto.UpdateContextRequest;
import xiaozhi.modules.cbcontext.entity.AgentCaseEntity;
import xiaozhi.modules.cbcontext.entity.ClientContextEntity;

/**
 * M2: Service for agent-client context management.
 */
public interface AgentContextService {

    /**
     * Bind an agent to a case.
     */
    AgentCaseEntity bindCase(BindCaseRequest request);

    /**
     * Unbind an agent from its case.
     */
    void unbindCase(String agentId, String reason);

    /**
     * Get the case binding for an agent.
     */
    AgentCaseEntity getCaseByAgent(String agentId);

    /**
     * Create or update client context for a case.
     */
    ClientContextEntity updateContext(UpdateContextRequest request);

    /**
     * Get the latest context for a case.
     */
    ClientContextEntity getLatestContext(String caseId);

    /**
     * Build a projection for an agent.
     * Returns only allowlisted, non-restricted fields, ≤400 tokens.
     */
    ProjectionResult buildProjection(String agentId, String sessionId);

    /**
     * Update consent status.
     */
    void updateConsent(String caseId, String consentStatus);
}