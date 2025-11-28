package com.zhzssp.BatPA.core;

import com.zhzssp.BatPA.adapter.jpa.JPAExecutor;
import com.zhzssp.BatPA.adapter.mybatis.MyBatisExecutor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ExecutionRouter<TMP> {

    private final JPAExecutor<TMP> jpaExecutor;
    private final MyBatisExecutor<TMP> myBatisExecutor;

    public ExecutionRouter(JPAExecutor<TMP> jpaExecutor, MyBatisExecutor<TMP> myBatisExecutor) {
        this.jpaExecutor = jpaExecutor;
        this.myBatisExecutor = myBatisExecutor;
    }

    public <R> List<R> route(Query<TMP> query, Class<R> projection) {

        // 1️⃣ 优先级最高：强制注解或标志
        if (query.isForceJPA()) {
            return jpaExecutor.execute(query, projection);
        }

        if (query.isForceMyBatis()) {
            return myBatisExecutor.execute(query, projection);
        }

        // 2️⃣ 判断批量操作
        if (query.isBatchOperation()) {
            return myBatisExecutor.execute(query, projection);
        }

        // 3️⃣ 判断复杂度：多条件 / 多表 join / 聚合
        if (query.getConditions().size() > 3 || query.isComplexJoin() || query.isAggregation()) {
            return myBatisExecutor.execute(query, projection);
        }

        // 4️⃣ 判断实体关系：级联操作
        if (query.hasCascadingRelations()) {
            return jpaExecutor.execute(query, projection);
        }

        // 5️⃣ 默认策略：简单单表 CRUD 或单条件查询 → JPA
        return jpaExecutor.execute(query, projection);
    }
}
