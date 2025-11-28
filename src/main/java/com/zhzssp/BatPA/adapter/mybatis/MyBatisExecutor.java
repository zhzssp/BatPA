package com.zhzssp.BatPA.adapter.mybatis;

import com.zhzssp.BatPA.core.Executor;
import com.zhzssp.BatPA.core.Query;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

// 暂定为泛型接口
@Component
public class MyBatisExecutor<T> implements Executor<T> {

    private final SqlSessionTemplate sqlSessionTemplate;

    public MyBatisExecutor(SqlSessionTemplate sqlSessionTemplate) {
        this.sqlSessionTemplate = sqlSessionTemplate;
    }

    @Override
    public <R> List<R> execute(Query<T> query, Class<R> projection) {
        System.out.println("MybatisExecutor: Executing query for class type " + query.getEntityClass().getSimpleName());
        return sqlSessionTemplate.selectList(
                "com.zhzssp.BatPA.mapper.UserMapper.queryByConditions",
                // 给queryByConditions传递参数
                query.getConditions()
        );
    }
}

