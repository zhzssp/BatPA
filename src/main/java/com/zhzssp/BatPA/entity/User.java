package com.zhzssp.BatPA.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
// Hibernate自动建表
@Table(name="users")
public class User {
    // 主键和主键生成策略
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private Integer age;
    private String province;
}
