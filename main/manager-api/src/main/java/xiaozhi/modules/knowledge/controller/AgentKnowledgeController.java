package xiaozhi.modules.knowledge.controller;

import java.util.List;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import xiaozhi.common.utils.Result;
import xiaozhi.modules.knowledge.entity.AgentKnowledgeEntity;
import xiaozhi.modules.knowledge.service.AgentKnowledgeService;

/**
 * Agent knowledge binding controller.
 * Binds RAG datasets or wiki spaces/pages to agents or templates.
 */
@AllArgsConstructor
@RestController
@RequestMapping("/api/agent-knowledge")
@Tag(name = "Agent Knowledge Binding")
public class AgentKnowledgeController {

    private final AgentKnowledgeService agentKnowledgeService;

    @GetMapping("/agent/{agentId}")
    @Operation(summary = "Get enabled knowledge bindings for an agent (including template-inherited)")
    @RequiresPermissions("sys:role:normal")
    public Result<List<AgentKnowledgeEntity>> getEnabledBindings(@PathVariable String agentId) {
        List<AgentKnowledgeEntity> bindings = agentKnowledgeService.getEnabledBindings(agentId);
        return new Result<List<AgentKnowledgeEntity>>().ok(bindings);
    }

    @PostMapping
    @Operation(summary = "Create knowledge binding")
    @RequiresPermissions("sys:role:normal")
    public Result<String> saveBinding(@RequestBody AgentKnowledgeEntity entity) {
        agentKnowledgeService.saveBinding(entity);
        return new Result<String>().ok(entity.getId());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update knowledge binding")
    @RequiresPermissions("sys:role:normal")
    public Result<Void> updateBinding(@PathVariable String id, @RequestBody AgentKnowledgeEntity entity) {
        entity.setId(id);
        agentKnowledgeService.saveBinding(entity);
        return new Result<Void>().ok(null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete knowledge binding")
    @RequiresPermissions("sys:role:normal")
    public Result<Void> deleteBinding(@PathVariable String id) {
        agentKnowledgeService.deleteBinding(id);
        return new Result<Void>().ok(null);
    }

    @PutMapping("/{id}/toggle")
    @Operation(summary = "Toggle binding enabled/disabled")
    @RequiresPermissions("sys:role:normal")
    public Result<Void> toggleEnabled(@PathVariable String id,
                                      @RequestParam Integer enabled) {
        agentKnowledgeService.toggleEnabled(id, enabled);
        return new Result<Void>().ok(null);
    }

    @GetMapping("/agent/{agentId}/wiki-pages")
    @Operation(summary = "Get approved wiki page IDs bound to an agent")
    @RequiresPermissions("sys:role:normal")
    public Result<List<String>> getApprovedWikiPageIds(@PathVariable String agentId) {
        List<String> pageIds = agentKnowledgeService.getApprovedWikiPageIds(agentId);
        return new Result<List<String>>().ok(pageIds);
    }
}