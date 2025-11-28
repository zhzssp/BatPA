package com.zhzssp.BatPA;

import com.zhzssp.BatPA.core.Query;
import com.zhzssp.BatPA.entity.User;
import com.zhzssp.BatPA.service.UserService;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
@MapperScan("com.zhzssp.BatPA.mapper")
public class BatPAApplication {

    public static void main(String[] args) {
        SpringApplication.run(BatPAApplication.class, args);
    }

    @Bean
    CommandLineRunner init(UserService userService) {
        return args -> {
            // 初始化查询数据
            Query<User> insertQ = Query.select(User.class)
                    .where("name", "Alice")
                    .where("age", 20)
                    .where("province", "SH");

            // JPA Executor: 单条件
            Query<User> q1 = Query.select(User.class).where("age", 20);
            q1.forceJPA();
            // 封装路由，对外暴露统一接口
            List<User> users1 = userService.query(q1);
            System.out.println("Execution Result: " + users1);

            // MyBatis Executor: 多条件
            Query<User> q2 = Query.select(User.class)
                    .where("age", 20)
                    .where("province", "SH");
            q2.forceJPA();
            List<User> users2 = userService.query(q2);
            System.out.println("Execution Result: " + users2);
        };
    }
}

