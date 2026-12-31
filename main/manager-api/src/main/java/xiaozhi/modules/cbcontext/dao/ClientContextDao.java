package xiaozhi.modules.cbcontext.dao;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import xiaozhi.modules.cbcontext.entity.ClientContextEntity;

/**
 * M2: DAO for versioned client context.
 */
public interface ClientContextDao extends BaseMapper<ClientContextEntity> {

    /**
     * Get the latest (highest version) context for a case.
     */
    ClientContextEntity findLatestByCaseId(String caseId);

    /**
     * Get all versions of context for a case (ordered by version desc).
     */
    List<ClientContextEntity> findAllVersionsByCaseId(String caseId);
}