package xiaozhi.modules.knowledge.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import xiaozhi.common.page.PageData;
import xiaozhi.common.utils.Result;
import xiaozhi.modules.knowledge.entity.WikiPageEntity;
import xiaozhi.modules.knowledge.service.WikiPageService;
import xiaozhi.modules.security.user.SecurityUser;

/**
 * Wiki page controller with versioning and approval workflow.
 */
@AllArgsConstructor
@RestController
@RequestMapping("/api/wiki-page")
@Tag(name = "Wiki Page Management")
public class WikiPageController {

    private final WikiPageService wikiPageService;

    @GetMapping("/page")
    @Operation(summary = "Page query wiki pages")
    @RequiresPermissions("sys:role:normal")
    public Result<PageData<WikiPageEntity>> page(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String spaceId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {

        Map<String, Object> params = new HashMap<>();
        params.put("title", title);
        params.put("spaceId", spaceId);
        params.put("status", status);
        params.put("page", page);
        params.put("limit", limit);

        PageData<WikiPageEntity> pageData = wikiPageService.page(params);
        return new Result<PageData<WikiPageEntity>>().ok(pageData);
    }

    @GetMapping("/list")
    @Operation(summary = "List wiki pages")
    @RequiresPermissions("sys:role:normal")
    public Result<List<WikiPageEntity>> list(
            @RequestParam(required = false) String spaceId,
            @RequestParam(required = false) String status) {

        Map<String, Object> params = new HashMap<>();
        params.put("spaceId", spaceId);
        params.put("status", status);

        List<WikiPageEntity> list = wikiPageService.list(params);
        return new Result<List<WikiPageEntity>>().ok(list);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get wiki page by ID")
    @RequiresPermissions("sys:role:normal")
    public Result<WikiPageEntity> get(@PathVariable String id) {
        WikiPageEntity entity = wikiPageService.get(id);
        return new Result<WikiPageEntity>().ok(entity);
    }

    @PostMapping
    @Operation(summary = "Create wiki page (draft status)")
    @RequiresPermissions("sys:role:normal")
    public Result<String> save(@RequestBody WikiPageEntity entity) {
        Long currentUserId = SecurityUser.getUserId();
        wikiPageService.save(entity, currentUserId);
        return new Result<String>().ok(entity.getId());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update wiki page (creates new version)")
    @RequiresPermissions("sys:role:normal")
    public Result<Void> update(@PathVariable String id,
                               @RequestBody WikiPageEntity entity,
                               @RequestParam(required = false) String diffSummary) {
        Long currentUserId = SecurityUser.getUserId();
        entity.setId(id);
        wikiPageService.update(entity, currentUserId, diffSummary);
        return new Result<Void>().ok(null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete wiki page")
    @RequiresPermissions("sys:role:normal")
    public Result<Void> delete(@PathVariable String id) {
        wikiPageService.delete(new String[]{id});
        return new Result<Void>().ok(null);
    }

    @PostMapping("/{id}/submit")
    @Operation(summary = "Submit page for review (draft -> in_review)")
    @RequiresPermissions("sys:role:normal")
    public Result<Void> submitForReview(@PathVariable String id) {
        Long currentUserId = SecurityUser.getUserId();
        wikiPageService.submitForReview(id, currentUserId);
        return new Result<Void>().ok(null);
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "Approve page (in_review -> approved). Self-approval forbidden.")
    @RequiresPermissions("sys:role:normal")
    public Result<Void> approve(@PathVariable String id) {
        Long currentUserId = SecurityUser.getUserId();
        wikiPageService.approve(id, currentUserId);
        return new Result<Void>().ok(null);
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "Reject page (in_review -> draft)")
    @RequiresPermissions("sys:role:normal")
    public Result<Void> reject(@PathVariable String id,
                               @RequestParam(required = false) String reason) {
        Long currentUserId = SecurityUser.getUserId();
        wikiPageService.reject(id, currentUserId, reason);
        return new Result<Void>().ok(null);
    }

    @PostMapping("/{id}/retire")
    @Operation(summary = "Retire page (approved -> retired)")
    @RequiresPermissions("sys:role:normal")
    public Result<Void> retire(@PathVariable String id) {
        Long currentUserId = SecurityUser.getUserId();
        wikiPageService.retire(id, currentUserId);
        return new Result<Void>().ok(null);
    }

    @GetMapping("/{id}/versions")
    @Operation(summary = "Get version history for a page")
    @RequiresPermissions("sys:role:normal")
    public Result<List<WikiPageEntity>> getVersionHistory(@PathVariable String id) {
        List<WikiPageEntity> versions = wikiPageService.getVersionHistory(id);
        return new Result<List<WikiPageEntity>>().ok(versions);
    }

    @GetMapping("/{id}/versions/{version}")
    @Operation(summary = "Get page content at a specific version")
    @RequiresPermissions("sys:role:normal")
    public Result<String> getPageContentAtVersion(@PathVariable String id,
                                                  @PathVariable Integer version) {
        String content = wikiPageService.getPageContentAtVersion(id, version);
        return new Result<String>().ok(content);
    }
}