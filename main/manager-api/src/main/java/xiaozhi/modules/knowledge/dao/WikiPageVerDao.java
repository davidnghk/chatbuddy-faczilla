package xiaozhi.modules.knowledge.dao;

import org.apache.ibatis.annotations.Mapper;

import xiaozhi.common.dao.BaseDao;
import xiaozhi.modules.knowledge.entity.WikiPageVerEntity;

/**
 * Wiki page version DAO.
 */
@Mapper
public interface WikiPageVerDao extends BaseDao<WikiPageVerEntity> {
}