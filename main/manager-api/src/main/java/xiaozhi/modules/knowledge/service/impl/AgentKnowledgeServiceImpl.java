package xiaozhi.modules.knowledge.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import xiaozhi.common.exception.RenException;
import xiaozhi.common.service.impl.BaseServiceImpl;
import xiaozhi.modules.knowledge.dao.AgentKnowledgeDao;
import xiaozhi.modules.knowledge.entity.AgentKnowledgeEntity;
import xiaozhi.modules.knowledge.service.AgentKnowledgeService;

/**
 * Agent knowledge binding service implementation.
 *
 * Binding rules:
 * - Top-k capped at 4 (hard limit from design doc).
 * - min_score default 0.62.
 * - Binding to wiki_page requires the page to be in approved status
 *   (enforced here; draft/in_review/retired pages cannot be bound).
 */
@Service
@AllArgsConstructor
@Slf4j
public class AgentKnowledgeServiceImpl extends BaseServiceImpl<AgentKnowledgeDao, AgentKnowledgeEntity>
        implements AgentKnowledgeService {

    private static final int MAX_TOP_K = 4;
    private static final BigDecimal DEFAULT_MIN_SCORE = new BigDecimal("0.62");

    private final xiaozhi.modules.knowledge.dao.WikiPageDao wikiPageDao;

    @Override
    public List<AgentKnowledgeEntity> getEnabledBindings(String agentId) {
        return baseDao.findEnabledByAgentId(agentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveBinding(AgentKnowledgeEntity entity) {
        // Validate top_k
        if (entity.getTopK() == null || entity.getTopK() > MAX_TOP_K) {
            entity.setTopK(MAX_TOP_K);
        }
        if (entity.getMinScore() == null) {
            entity.setMinScore(DEFAULT_MIN_SCORE);
        }

        // Validate wiki_page binding: only approved pages can be bound
        if ("wiki_page".equals(entity.getSourceType())) {
            xiaozhi.modules.knowledge.entity.WikiPageEntity page = wikiPageDao.selectById(entity.getSourceId());
            if (page == null) {
                throw new RenException("Wiki page not found: " + entity.getSourceId());
            }
            if (!"approved".equals(page.getStatus())) {
                throw new RenException("Only approved wiki pages can be bound to agents. Page status: " + page.getStatus());
            }
        }

        // Validate agent/template exclusivity
        if (entity.getAgentId() == null && entity.getTemplateId() == null) {
            throw new RenException("Binding must have either agentId or templateId");
        }
        if (entity.getAgentId() != null && entity.getTemplateId() != null) {
            throw new RenException("Binding cannot have both agentId and templateId");
        }

        if (entity.getEnabled() == null) {
            entity.setEnabled(1);
        }

        if (entity.getId() != null) {
            baseDao.updateById(entity);
        } else {
            baseDao.insert(entity);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBinding(String id) {
        baseDao.deleteById(id);
    }

    @Override
    public List<String> getApprovedWikiPageIds(String agentId) {
        return baseDao.findApprovedWikiPageIds(agentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleEnabled(String id, Integer enabled) {
        AgentKnowledgeEntity entity = baseDao.selectById(id);
        if (entity == null) {
            throw new RenException("Binding not found: " + id);
        }
        entity.setEnabled(enabled);
        baseDao.updateById(entity);
    }
}