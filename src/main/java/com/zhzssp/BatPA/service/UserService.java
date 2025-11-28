package com.zhzssp.BatPA.service;

import com.zhzssp.BatPA.core.Query;
import com.zhzssp.BatPA.core.ExecutionRouter;
import com.zhzssp.BatPA.entity.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final ExecutionRouter router;

    public UserService(ExecutionRouter router) { this.router = router; }

    public <T> List<T> query(Query<T> query) {
        return router.route(query, query.getEntityClass());
    }
}

