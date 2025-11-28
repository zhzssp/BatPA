package com.zhzssp.BatPA.adapter.jpa;
import com.zhzssp.BatPA.core.Query;

import java.util.List;
import java.util.Optional;

// JPA repo统一接口
public interface UnifiedRepository<T, ID> {

    // 基础 CRUD
    T save(T entity);
    Optional<T> findById(ID id);
    void deleteById(ID id);

    // 统一查询接口，Query 为 DSL 对象
    <R> List<R> query(Query<T> query, Class<R> projection);

    // 强制使用 MyBatis 查询
    <R> List<R> queryWithMyBatis(Query<T> query, Class<R> projection);
}

