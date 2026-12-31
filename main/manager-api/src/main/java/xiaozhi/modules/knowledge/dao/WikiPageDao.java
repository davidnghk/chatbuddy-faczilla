package xiaozhi.modules.knowledge.dao;

import org.apache.ibatis.annotations.Mapper;

import xiaozhi.common.dao.BaseDao;
import xiaozhi.modules.knowledge.entity.WikiPageEntity;

/**
 * Wiki page DAO.
 */
@Mapper
public interface WikiPageDao extends BaseDao<WikiPageEntity> {
}