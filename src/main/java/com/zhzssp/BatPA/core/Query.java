package com.zhzssp.BatPA.core;

import java.util.HashMap;
import java.util.Map;

public class Query<T> {
    private Class<T> entityClass;
    private Map<String, Object> conditions = new HashMap<>();
    private int page = 0;
    private int size = 10;

    private Query(Class<T> entityClass) { this.entityClass = entityClass; }

    public static <T> Query<T> select(Class<T> clazz) { return new Query<>(clazz); }    // 自动识别类型

    // 根据条件更新当前Query
    public Query<T> where(String field, Object value) {
        conditions.put(field, value);
        return this;
    }

    // 根据页面信息更新当前Query
    public Query<T> page(int page, int size) { this.page = page; this.size = size; return this; }

    public Class<T> getEntityClass() { return entityClass; }
    public Map<String, Object> getConditions() { return conditions; }
    public int getPage() { return page; }
    public int getSize() { return size; }
}

