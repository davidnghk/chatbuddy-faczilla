package xiaozhi.modules.knowledge.dao;

import org.apache.ibatis.annotations.Mapper;

import xiaozhi.common.dao.BaseDao;
import xiaozhi.modules.knowledge.entity.KnowledgeTraceEntity;

/**
 * Knowledge retrieval trace DAO.
 */
@Mapper
public interface KnowledgeTraceDao extends BaseDao<KnowledgeTraceEntity> {
}