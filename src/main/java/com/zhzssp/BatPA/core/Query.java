package com.zhzssp.BatPA.core;

import java.util.HashMap;
import java.util.Map;

public class Query<T> {
    private Class<T> entityClass;
    private Map<String, Object> conditions = new HashMap<>();
    private int page = 0;
    private int size = 10;

    // --- 路由标志 ---
    private boolean forceJPA = false;
    private boolean forceMyBatis = false;
    private boolean batchOperation = false;
    private boolean complexJoin = false;
    private boolean aggregation = false;
    private boolean cascadingRelations = false;

    private Query(Class<T> entityClass) { this.entityClass = entityClass; }

    public static <T> Query<T> select(Class<T> clazz) { return new Query<>(clazz); }    // 自动识别类型

    // 根据条件更新当前Query
    public Query<T> where(String field, Object value) {
        conditions.put(field, value);
        return this;
    }

    // 根据页面信息更新当前Query
    public Query<T> page(int page, int size) { this.page = page; this.size = size; return this; }

    // ==================== 设置路由标志，可链式调用 ====================

    /** 强制使用 JPA **/
    public Query<T> forceJPA() {
        this.forceJPA = true;
        return this;
    }

    /** 强制使用 MyBatis **/
    public Query<T> forceMyBatis() {
        this.forceMyBatis = true;
        return this;
    }

    /** 标记批量操作 **/
    public Query<T> batchOperation() {
        this.batchOperation = true;
        return this;
    }

    /** 标记复杂 join **/
    public Query<T> complexJoin() {
        this.complexJoin = true;
        return this;
    }

    /** 标记聚合查询 **/
    public Query<T> aggregation() {
        this.aggregation = true;
        return this;
    }

    /** 标记存在级联关系 **/
    public Query<T> cascadingRelations() {
        this.cascadingRelations = true;
        return this;
    }

    // ==================== Getter 方法 ====================
    public Class<T> getEntityClass() { return entityClass; }
    public Map<String, Object> getConditions() { return conditions; }
    public int getPage() { return page; }
    public int getSize() { return size; }

    public boolean isForceJPA() { return forceJPA; }
    public boolean isForceMyBatis() { return forceMyBatis; }
    public boolean isBatchOperation() { return batchOperation; }
    public boolean isComplexJoin() { return complexJoin; }
    public boolean isAggregation() { return aggregation; }
    public boolean hasCascadingRelations() { return cascadingRelations; }
}

