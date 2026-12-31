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
import xiaozhi.modules.knowledge.entity.WikiSpaceEntity;
import xiaozhi.modules.knowledge.service.WikiSpaceService;

/**
 * Wiki space controller.
 */
@AllArgsConstructor
@RestController
@RequestMapping("/api/wiki-space")
@Tag(name = "Wiki Space Management")
public class WikiSpaceController {

    private final WikiSpaceService wikiSpaceService;

    @GetMapping("/page")
    @Operation(summary = "Page query wiki spaces")
    @RequiresPermissions("sys:role:normal")
    public Result<PageData<WikiSpaceEntity>> page(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {

        Map<String, Object> params = new HashMap<>();
        params.put("name", name);
        params.put("status", status);
        params.put("page", page);
        params.put("limit", limit);

        PageData<WikiSpaceEntity> pageData = wikiSpaceService.page(params);
        return new Result<PageData<WikiSpaceEntity>>().ok(pageData);
    }

    @GetMapping("/list")
    @Operation(summary = "List wiki spaces")
    @RequiresPermissions("sys:role:normal")
    public Result<List<WikiSpaceEntity>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status) {

        Map<String, Object> params = new HashMap<>();
        params.put("name", name);
        params.put("status", status);

        List<WikiSpaceEntity> list = wikiSpaceService.list(params);
        return new Result<List<WikiSpaceEntity>>().ok(list);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get wiki space by ID")
    @RequiresPermissions("sys:role:normal")
    public Result<WikiSpaceEntity> get(@PathVariable String id) {
        WikiSpaceEntity entity = wikiSpaceService.get(id);
        return new Result<WikiSpaceEntity>().ok(entity);
    }

    @PostMapping
    @Operation(summary = "Create wiki space")
    @RequiresPermissions("sys:role:normal")
    public Result<String> save(@RequestBody WikiSpaceEntity entity) {
        wikiSpaceService.save(entity);
        return new Result<String>().ok(entity.getId());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update wiki space")
    @RequiresPermissions("sys:role:normal")
    public Result<Void> update(@PathVariable String id, @RequestBody WikiSpaceEntity entity) {
        entity.setId(id);
        wikiSpaceService.update(entity);
        return new Result<Void>().ok(null);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete wiki space")
    @RequiresPermissions("sys:role:normal")
    public Result<Void> delete(@PathVariable String id) {
        wikiSpaceService.delete(new String[]{id});
        return new Result<Void>().ok(null);
    }
}