package xiaozhi.modules.knowledge.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import xiaozhi.common.service.impl.BaseServiceImpl;
import xiaozhi.modules.knowledge.dao.KnowledgeTraceDao;
import xiaozhi.modules.knowledge.entity.KnowledgeTraceEntity;
import xiaozhi.modules.knowledge.service.KnowledgeTraceService;

/**
 * Knowledge retrieval trace service implementation.
 */
@Service
@AllArgsConstructor
@Slf4j
public class KnowledgeTraceServiceImpl extends BaseServiceImpl<KnowledgeTraceDao, KnowledgeTraceEntity>
        implements KnowledgeTraceService {

    @Override
    public void recordTrace(KnowledgeTraceEntity trace) {
        baseDao.insert(trace);
    }

    @Override
    public List<KnowledgeTraceEntity> getSessionTraces(String sessionId) {
        QueryWrapper<KnowledgeTraceEntity> query = new QueryWrapper<>();
        query.eq("session_id", sessionId);
        query.orderByAsc("created_at");
        return baseDao.selectList(query);
    }

    @Override
    public List<KnowledgeTraceEntity> getAgentTraces(String agentId, Integer limit) {
        QueryWrapper<KnowledgeTraceEntity> query = new QueryWrapper<>();
        query.eq("agent_id", agentId);
        query.orderByDesc("created_at");
        if (limit != null && limit > 0) {
            query.last("LIMIT " + limit);
        }
        return baseDao.selectList(query);
    }
}