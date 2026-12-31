package xiaozhi.modules.knowledge.dao;

import org.apache.ibatis.annotations.Mapper;

import xiaozhi.common.dao.BaseDao;
import xiaozhi.modules.knowledge.entity.WikiSpaceEntity;

/**
 * Wiki space DAO.
 */
@Mapper
public interface WikiSpaceDao extends BaseDao<WikiSpaceEntity> {
}