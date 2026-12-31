package xiaozhi.modules.knowledge.service;

import java.util.List;

import xiaozhi.common.page.PageData;
import xiaozhi.common.service.BaseService;
import xiaozhi.modules.knowledge.entity.WikiSpaceEntity;

/**
 * Wiki space service.
 */
public interface WikiSpaceService extends BaseService<WikiSpaceEntity> {

    PageData<WikiSpaceEntity> page(java.util.Map<String, Object> params);

    List<WikiSpaceEntity> list(java.util.Map<String, Object> params);

    WikiSpaceEntity get(String id);

    void save(WikiSpaceEntity entity);

    void update(WikiSpaceEntity entity);

    void delete(String[] ids);
}