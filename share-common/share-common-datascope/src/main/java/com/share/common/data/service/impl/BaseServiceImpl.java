package com.share.common.data.service.impl;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.share.common.core.web.domain.BaseEntity;
import com.share.common.security.utils.SecurityUtils;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Date;

public class BaseServiceImpl<M extends BaseMapper<T>, T extends BaseEntity> extends ServiceImpl<M, T> {
    @Override
    public boolean saveBatch(Collection<T> entityList, int batchSize) {
        entityList.forEach(this::buildEntity);
        return super.saveBatch(entityList, batchSize);
    }

    @Override
    public boolean save(T entity) {
        buildEntity(entity);
        return super.save(entity);
    }

    @Override
    public boolean saveOrUpdate(T entity) {
        buildEntity(entity);
        return super.saveOrUpdate(entity);
    }

    @Override
    public boolean saveOrUpdateBatch(Collection<T> entityList, int batchSize) {
        entityList.forEach(this::buildEntity);
        return super.saveOrUpdateBatch(entityList, batchSize);
    }

    @Override
    public boolean updateBatchById(Collection<T> entityList, int batchSize) {
        entityList.forEach(this::buildEntity);
        return super.updateBatchById(entityList, batchSize);
    }

    @Override
    public boolean updateById(T entity) {
        buildEntity(entity);
        return super.updateById(entity);
    }

    /**
     * 构建实体审计信息
     */
    protected void buildEntity(T entity) {
        if (entity == null) {
            return;
        }

        String username = getCurrentUsername();
        Date now = new Date();

        if (entity.getId() == null) {
            // 新增操作
            entity.setCreateBy(username);
            entity.setCreateTime(now);
            entity.setDelFlag("0"); // 默认未删除
        }

        // 更新操作（无论是新增还是修改都设置更新信息）
        entity.setUpdateBy(username);
        entity.setUpdateTime(now);
    }

    /**
     * 获取当前用户名（可重写的方法）
     */
    protected String getCurrentUsername() {
        try {
            // 这里使用SecurityUtils获取当前用户
            return SecurityUtils.getUsername();
        } catch (Exception e) {
            // 如果获取失败，返回系统用户或空字符串
            return "system";
        }
    }

    /**
     * 逻辑删除方法
     */
    public boolean removeLogicById(Long id) {
        T entity;
        try {
            // 通过反射创建实体实例
            entity = entityClass.getDeclaredConstructor().newInstance();
            entity.setId(id);
            buildEntity(entity);
            entity.setDelFlag("2"); // 标记为删除
            return updateById(entity);
        } catch (Exception e) {
            throw new RuntimeException("逻辑删除失败", e);
        }
    }

    /**
     * 批量逻辑删除
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean removeLogicByIds(Collection<Long> ids) {
        return ids.stream()
                .map(this::removeLogicById)
                .reduce(true, (a, b) -> a && b);
    }
}
