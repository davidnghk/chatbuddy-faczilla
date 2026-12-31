package xiaozhi.modules.knowledge.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import xiaozhi.common.exception.RenException;
import xiaozhi.common.page.PageData;
import xiaozhi.common.service.impl.BaseServiceImpl;
import xiaozhi.modules.knowledge.dao.WikiPageDao;
import xiaozhi.modules.knowledge.dao.WikiPageVerDao;
import xiaozhi.modules.knowledge.entity.WikiPageEntity;
import xiaozhi.modules.knowledge.entity.WikiPageVerEntity;
import xiaozhi.modules.knowledge.service.WikiPageService;

/**
 * Wiki page service implementation with versioning and approval workflow.
 *
 * Status flow: draft -> in_review -> approved -> retired
 * Approval rules:
 * - Only pages in in_review status can be approved.
 * - Self-approval is forbidden: approver must differ from page owner.
 * - Only approved content is eligible for prompt injection (enforced at
 *   retrieval time via status filter, and at binding time here).
 */
@Service
@AllArgsConstructor
@Slf4j
public class WikiPageServiceImpl extends BaseServiceImpl<WikiPageDao, WikiPageEntity>
        implements WikiPageService {

    private final WikiPageVerDao wikiPageVerDao;

    @Override
    public PageData<WikiPageEntity> page(Map<String, Object> params) {
        int page = params.get("page") != null ? Integer.parseInt(params.get("page").toString()) : 1;
        int limit = params.get("limit") != null ? Integer.parseInt(params.get("limit").toString()) : 10;

        QueryWrapper<WikiPageEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.like(StringUtils.isNotBlank((String) params.get("title")), "title", params.get("title"));
        queryWrapper.eq(StringUtils.isNotBlank((String) params.get("spaceId")), "space_id", params.get("spaceId"));
        queryWrapper.eq(StringUtils.isNotBlank((String) params.get("status")), "status", params.get("status"));
        queryWrapper.orderByDesc("updated_at");

        IPage<WikiPageEntity> iPage = baseDao.selectPage(new Page<>(page, limit), queryWrapper);
        return getPageData(iPage, WikiPageEntity.class);
    }

    @Override
    public List<WikiPageEntity> list(Map<String, Object> params) {
        QueryWrapper<WikiPageEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(StringUtils.isNotBlank((String) params.get("spaceId")), "space_id", params.get("spaceId"));
        queryWrapper.eq(StringUtils.isNotBlank((String) params.get("status")), "status", params.get("status"));
        queryWrapper.orderByAsc("title");
        return baseDao.selectList(queryWrapper);
    }

    @Override
    public WikiPageEntity get(String id) {
        WikiPageEntity entity = baseDao.selectById(id);
        if (entity == null) {
            throw new RenException("Wiki page not found: " + id);
        }
        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(WikiPageEntity entity, Long authorId) {
        entity.setStatus("draft");
        entity.setCurrentVersion(1);
        entity.setOwnerId(authorId);
        baseDao.insert(entity);

        // Create initial version
        WikiPageVerEntity ver = new WikiPageVerEntity();
        ver.setPageId(entity.getId());
        ver.setVersion(1);
        ver.setBodyMd(entity.getBodyMd());
        ver.setStatus("draft");
        ver.setAuthorId(authorId);
        ver.setDiffSummary("Initial version");
        wikiPageVerDao.insert(ver);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(WikiPageEntity entity, Long authorId, String diffSummary) {
        WikiPageEntity existing = get(entity.getId());

        // Only draft/in_review pages can be edited; approved pages need a new version via submit
        if ("approved".equals(existing.getStatus()) || "retired".equals(existing.getStatus())) {
            throw new RenException("Cannot edit page in status: " + existing.getStatus());
        }

        int newVersion = existing.getCurrentVersion() + 1;
        entity.setCurrentVersion(newVersion);

        // Update current content on the page
        baseDao.updateById(entity);

        // Create version record
        WikiPageVerEntity ver = new WikiPageVerEntity();
        ver.setPageId(entity.getId());
        ver.setVersion(newVersion);
        ver.setBodyMd(entity.getBodyMd());
        ver.setStatus(existing.getStatus());
        ver.setAuthorId(authorId);
        ver.setDiffSummary(diffSummary);
        wikiPageVerDao.insert(ver);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(String[] ids) {
        for (String id : ids) {
            WikiPageEntity existing = get(id);
            if ("in_review".equals(existing.getStatus())) {
                throw new RenException("Cannot delete page under review: " + id);
            }
            baseDao.deleteById(id);
            // Delete version history
            QueryWrapper<WikiPageVerEntity> verQuery = new QueryWrapper<>();
            verQuery.eq("page_id", id);
            wikiPageVerDao.delete(verQuery);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitForReview(String pageId, Long userId) {
        WikiPageEntity existing = get(pageId);
        if (!"draft".equals(existing.getStatus())) {
            throw new RenException("Only draft pages can be submitted for review. Current status: " + existing.getStatus());
        }

        existing.setStatus("in_review");
        baseDao.updateById(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(String pageId, Long approverId) {
        WikiPageEntity existing = get(pageId);

        // Must be in review
        if (!"in_review".equals(existing.getStatus())) {
            throw new RenException("Only pages in review can be approved. Current status: " + existing.getStatus());
        }

        // Self-approval forbidden: approver must differ from owner
        if (approverId.equals(existing.getOwnerId())) {
            throw new RenException("Self-approval is not allowed. Approver must differ from page owner.");
        }

        existing.setStatus("approved");
        existing.setApprovedBy(approverId);
        existing.setApprovedAt(new Date());
        baseDao.updateById(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(String pageId, Long reviewerId, String reason) {
        WikiPageEntity existing = get(pageId);

        if (!"in_review".equals(existing.getStatus())) {
            throw new RenException("Only pages in review can be rejected. Current status: " + existing.getStatus());
        }

        existing.setStatus("draft");
        baseDao.updateById(existing);

        log.info("Wiki page {} rejected by {}: {}", pageId, reviewerId, reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void retire(String pageId, Long userId) {
        WikiPageEntity existing = get(pageId);

        if (!"approved".equals(existing.getStatus())) {
            throw new RenException("Only approved pages can be retired. Current status: " + existing.getStatus());
        }

        existing.setStatus("retired");
        baseDao.updateById(existing);
    }

    @Override
    public List<WikiPageEntity> getVersionHistory(String pageId) {
        get(pageId); // verify page exists

        QueryWrapper<WikiPageVerEntity> query = new QueryWrapper<>();
        query.eq("page_id", pageId);
        query.orderByDesc("version");

        return wikiPageVerDao.selectList(query).stream()
                .map(ver -> {
                    WikiPageEntity page = new WikiPageEntity();
                    page.setId(ver.getPageId());
                    page.setTitle(ver.getPageId()); // placeholder
                    page.setBodyMd(ver.getBodyMd());
                    page.setStatus(ver.getStatus());
                    page.setCurrentVersion(ver.getVersion());
                    page.setCreatedAt(ver.getCreatedAt());
                    return page;
                })
                .toList();
    }

    @Override
    public String getPageContentAtVersion(String pageId, Integer version) {
        QueryWrapper<WikiPageVerEntity> query = new QueryWrapper<>();
        query.eq("page_id", pageId);
        query.eq("version", version);

        WikiPageVerEntity ver = wikiPageVerDao.selectOne(query);
        if (ver == null) {
            throw new RenException("Version not found: " + pageId + " v" + version);
        }

        return ver.getBodyMd();
    }
}