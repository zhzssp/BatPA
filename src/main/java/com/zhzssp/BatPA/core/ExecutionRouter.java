package com.zhzssp.BatPA.core;

import com.zhzssp.BatPA.adapter.jpa.JPAExecutor;
import com.zhzssp.BatPA.adapter.mybatis.MyBatisExecutor;
import org.springframework.stereotype.Component;

import java.util.List;

// 这里直接实例化为xxx<Object>，实际使用中可根据需要调整
@Component
public class ExecutionRouter<TMP> {
    private final JPAExecutor<TMP> jpaExecutor;
    private final MyBatisExecutor<TMP> myBatisExecutor;

    public ExecutionRouter(JPAExecutor<TMP> jpaExecutor, MyBatisExecutor<TMP> myBatisExecutor) {
        this.jpaExecutor = jpaExecutor;
        this.myBatisExecutor = myBatisExecutor;
    }

    public <R> List<R> route(Query<TMP> query, Class<R> projection) {
        // 简单路由逻辑：如果查询条件超过1个，使用MyBatis执行器，否则使用JPA执行器
        if (query.getConditions().size() > 1) {
            return myBatisExecutor.execute(query, projection);
        }
        return jpaExecutor.execute(query, projection);
    }
}

