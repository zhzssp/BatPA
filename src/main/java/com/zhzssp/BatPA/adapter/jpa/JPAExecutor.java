package com.zhzssp.BatPA.adapter.jpa;

import com.zhzssp.BatPA.core.Executor;
import com.zhzssp.BatPA.core.Query;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import org.springframework.stereotype.Component;

import java.util.List;

// JPA执行器泛型接口
@Component
public class JPAExecutor<T> implements Executor<T> {
    @PersistenceContext
    private EntityManager em;

    @Override
    public <R> List<R> execute(Query<T> query, Class<R> projection) {
        System.out.println("JPAExecutor: Executing query for class type " + query.getEntityClass().getSimpleName());

        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<R> cq = cb.createQuery(projection);
        Root<T> root = cq.from(query.getEntityClass());

        // 构建查询条件
        // 目前只支持等值 AND 条件，还没有实现复杂链式逻辑（OR、多层嵌套、排序）
        if (!query.getConditions().isEmpty()) {
            Predicate[] predicates = query.getConditions().entrySet().stream()
                    .map(e -> cb.equal(root.get(e.getKey()), e.getValue()))
                    .toArray(Predicate[]::new);
            cq.where(predicates);
        }

        // 执行查询、分页并返回结果
        return em.createQuery(cq)
                .setFirstResult(query.getPage() * query.getSize())
                .setMaxResults(query.getSize())
                .getResultList();
    }
}


