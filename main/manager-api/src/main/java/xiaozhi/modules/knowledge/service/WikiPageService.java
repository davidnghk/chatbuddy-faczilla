package xiaozhi.modules.knowledge.service;

import java.util.List;

import xiaozhi.common.page.PageData;
import xiaozhi.common.service.BaseService;
import xiaozhi.modules.knowledge.entity.WikiPageEntity;

/**
 * Wiki page service with versioning and approval workflow.
 */
public interface WikiPageService extends BaseService<WikiPageEntity> {

    PageData<WikiPageEntity> page(java.util.Map<String, Object> params);

    List<WikiPageEntity> list(java.util.Map<String, Object> params);

    WikiPageEntity get(String id);

    /**
     * Create page with initial version (draft status).
     */
    void save(WikiPageEntity entity, Long authorId);

    /**
     * Update page body (creates new version, status stays as-is unless specified).
     */
    void update(WikiPageEntity entity, Long authorId, String diffSummary);

    void delete(String[] ids);

    /**
     * Submit page for review: draft -> in_review.
     */
    void submitForReview(String pageId, Long userId);

    /**
     * Approve page: in_review -> approved.
     * Rejects self-approval (approver must differ from page owner or last author).
     */
    void approve(String pageId, Long approverId);

    /**
     * Reject page: in_review -> draft.
     */
    void reject(String pageId, Long reviewerId, String reason);

    /**
     * Retire page: approved -> retired.
     */
    void retire(String pageId, Long userId);

    /**
     * Get version history for a page.
     */
    List<WikiPageEntity> getVersionHistory(String pageId);

    /**
     * Get page content at a specific version.
     */
    String getPageContentAtVersion(String pageId, Integer version);
}