package xiaozhi.modules.knowledge.controller;

import java.util.List;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import xiaozhi.common.utils.Result;
import xiaozhi.modules.knowledge.entity.KnowledgeTraceEntity;
import xiaozhi.modules.knowledge.service.KnowledgeTraceService;

/**
 * Knowledge retrieval trace controller for auditing.
 */
@AllArgsConstructor
@RestController
@RequestMapping("/api/knowledge-trace")
@Tag(name = "Knowledge Retrieval Trace")
public class KnowledgeTraceController {

    private final KnowledgeTraceService knowledgeTraceService;

    @GetMapping("/session/{sessionId}")
    @Operation(summary = "Get traces for a session")
    @RequiresPermissions("sys:role:normal")
    public Result<List<KnowledgeTraceEntity>> getSessionTraces(@PathVariable String sessionId) {
        List<KnowledgeTraceEntity> traces = knowledgeTraceService.getSessionTraces(sessionId);
        return new Result<List<KnowledgeTraceEntity>>().ok(traces);
    }

    @GetMapping("/agent/{agentId}")
    @Operation(summary = "Get traces for an agent")
    @RequiresPermissions("sys:role:normal")
    public Result<List<KnowledgeTraceEntity>> getAgentTraces(@PathVariable String agentId,
                                                             @RequestParam(required = false) Integer limit) {
        List<KnowledgeTraceEntity> traces = knowledgeTraceService.getAgentTraces(agentId, limit);
        return new Result<List<KnowledgeTraceEntity>>().ok(traces);
    }
}