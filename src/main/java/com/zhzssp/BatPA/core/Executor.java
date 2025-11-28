package com.zhzssp.BatPA.core;

import java.util.List;

// 执行器通用接口
public interface Executor<T> {
    <R> List<R> execute(Query<T> query, Class<R> projection);
}

