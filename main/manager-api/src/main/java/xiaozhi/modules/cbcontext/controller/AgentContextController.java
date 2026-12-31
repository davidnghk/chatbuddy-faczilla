package xiaozhi.modules.cbcontext.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;
import xiaozhi.common.utils.Result;
import xiaozhi.modules.cbcontext.dto.BindCaseRequest;
import xiaozhi.modules.cbcontext.dto.ProjectionResult;
import xiaozhi.modules.cbcontext.dto.UpdateContextRequest;
import xiaozhi.modules.cbcontext.entity.AgentCaseEntity;
import xiaozhi.modules.cbcontext.entity.ClientContextEntity;
import xiaozhi.modules.cbcontext.service.AgentContextService;

/**
 * M2: Controller for agent-client context management.
 */
@AllArgsConstructor
@RestController
@RequestMapping("/api/cbcontext")
public class AgentContextController {

    private final AgentContextService agentContextService;

    /**
     * Bind an agent to a case.
     */
    @PostMapping("/bind")
    public Result<String> bindCase(@RequestBody BindCaseRequest request) {
        AgentCaseEntity result = agentContextService.bindCase(request);
        return new Result<String>().ok(result.getId() != null ? result.getId().toString() : null);
    }

    /**
     * Unbind an agent from its case.
     */
    @PostMapping("/unbind")
    public Result<Void> unbindCase(@RequestParam String agentId, @RequestParam String reason) {
        agentContextService.unbindCase(agentId, reason);
        return new Result<Void>().ok(null);
    }

    /**
     * Get the case binding for an agent.
     */
    @GetMapping("/case")
    public Result<AgentCaseEntity> getCase(@RequestParam String agentId) {
        AgentCaseEntity result = agentContextService.getCaseByAgent(agentId);
        return new Result<AgentCaseEntity>().ok(result);
    }

    /**
     * Update client context for a case.
     */
    @PostMapping("/context/update")
    public Result<String> updateContext(@RequestBody UpdateContextRequest request) {
        ClientContextEntity result = agentContextService.updateContext(request);
        return new Result<String>().ok(result.getId() != null ? result.getId().toString() : null);
    }

    /**
     * Get the latest context for a case.
     */
    @GetMapping("/context/latest")
    public Result<ClientContextEntity> getLatestContext(@RequestParam String caseId) {
        ClientContextEntity result = agentContextService.getLatestContext(caseId);
        return new Result<ClientContextEntity>().ok(result);
    }

    /**
     * Build a projection for an agent (called by xiaozhi-server).
     * Returns only allowlisted, non-restricted fields, ≤400 tokens.
     */
    @GetMapping("/agent/context/projection")
    public Result<ProjectionResult> buildProjection(
            @RequestParam String agentId,
            @RequestParam(required = false) String sessionId) {
        ProjectionResult result = agentContextService.buildProjection(agentId, sessionId);
        return new Result<ProjectionResult>().ok(result);
    }

    /**
     * Update consent status for a case.
     */
    @PostMapping("/consent/update")
    public Result<Void> updateConsent(@RequestParam String caseId, @RequestParam String consentStatus) {
        agentContextService.updateConsent(caseId, consentStatus);
        return new Result<Void>().ok(null);
    }
}