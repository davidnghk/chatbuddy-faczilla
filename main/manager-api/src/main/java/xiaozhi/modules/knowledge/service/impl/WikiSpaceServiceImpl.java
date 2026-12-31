package xiaozhi.modules.knowledge.service.impl;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import xiaozhi.common.exception.RenException;
import xiaozhi.common.page.PageData;
import xiaozhi.common.service.impl.BaseServiceImpl;
import xiaozhi.modules.knowledge.dao.WikiSpaceDao;
import xiaozhi.modules.knowledge.entity.WikiSpaceEntity;
import xiaozhi.modules.knowledge.service.WikiSpaceService;

/**
 * Wiki space service implementation.
 */
@Service
@AllArgsConstructor
@Slf4j
public class WikiSpaceServiceImpl extends BaseServiceImpl<WikiSpaceDao, WikiSpaceEntity>
        implements WikiSpaceService {

    @Override
    public PageData<WikiSpaceEntity> page(Map<String, Object> params) {
        int page = params.get("page") != null ? Integer.parseInt(params.get("page").toString()) : 1;
        int limit = params.get("limit") != null ? Integer.parseInt(params.get("limit").toString()) : 10;

        QueryWrapper<WikiSpaceEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.like(StringUtils.isNotBlank((String) params.get("name")), "name", params.get("name"));
        queryWrapper.eq(StringUtils.isNotBlank((String) params.get("status")), "status", params.get("status"));
        queryWrapper.orderByDesc("created_at");

        IPage<WikiSpaceEntity> iPage = baseDao.selectPage(new Page<>(page, limit), queryWrapper);
        return getPageData(iPage, WikiSpaceEntity.class);
    }

    @Override
    public List<WikiSpaceEntity> list(Map<String, Object> params) {
        QueryWrapper<WikiSpaceEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.like(StringUtils.isNotBlank((String) params.get("name")), "name", params.get("name"));
        queryWrapper.eq(StringUtils.isNotBlank((String) params.get("status")), "status", params.get("status"));
        queryWrapper.orderByAsc("name");
        return baseDao.selectList(queryWrapper);
    }

    @Override
    public WikiSpaceEntity get(String id) {
        WikiSpaceEntity entity = baseDao.selectById(id);
        if (entity == null) {
            throw new RenException("Wiki space not found: " + id);
        }
        return entity;
    }

    @Override
    public void save(WikiSpaceEntity entity) {
        entity.setStatus("active");
        baseDao.insert(entity);
    }

    @Override
    public void update(WikiSpaceEntity entity) {
        get(entity.getId()); // verify exists
        baseDao.updateById(entity);
    }

    @Override
    public void delete(String[] ids) {
        for (String id : ids) {
            get(id); // verify exists
            baseDao.deleteById(id);
        }
    }
}