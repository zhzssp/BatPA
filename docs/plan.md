JPA + MyBatis 混合封装（Query Router）——初步规划文档
========================================

> 目标：实现一个对外统一 API 的持久层封装库。简单 CRUD 使用 JPA，复杂/动态 SQL 使用 MyBatis。提供 Query DSL，自动路由决策，统一实体映射与事务管理，方便在企业级项目中替代分散使用两套持久层的繁杂。

* * *

1. 核心理念

-------

* **统一接口**：对上游业务暴露统一的 Repository/Service 接口。

* **智能路由**：根据调用特征（如 Query 对象、注解、方法签名）自动决定走 JPA 还是 MyBatis。

* **最小入侵**：尽量兼容现有 JPA 实体和 MyBatis Mapper，便于渐进式迁移。

* **事务与缓存统一管理**：使用 Spring 事务抽象，保证跨引擎事务一致性；对接二级缓存策略（可选）。

* * *

2. 目标用户与适用场景

------------

* 需要同时处理大量 CRUD 和少量复杂/高性能 SQL 的中大型系统（电商、金融、数据统计、报表系统）。

* 希望将 SQL 复杂度集中管理，但又想保留 JPA 的便利性。

* * *

3. 技术栈建议

--------

* 运行时与框架
  
  * Java 17（或 21）
  
  * Spring Boot 3.x
  
  * Spring Data JPA (Hibernate)
  
  * MyBatis Spring Boot Starter (MyBatis-Plus 可选)

* 构建/工具
  
  * Maven 或 Gradle
  
  * Lombok
  
  * MapStruct（实体/DTO 映射）
  
  * Flyway 或 Liquibase（数据库迁移）

* 持久化相关
  
  * Hibernate（JPA 实现）
  
  * MyBatis（XML/注解 + 动态 SQL）
  
  * HikariCP（数据源）

* 测试
  
  * JUnit 5
  
  * Testcontainers（集成测试用真实 DB）
  
  * Mockito

* 可选/增强
  
  * QueryDSL（可选的替代或补充 Query DSL）
  
  * Redis（缓存层，用于加速复杂查询或缓存元数据）
  
  * Prometheus + Micrometer（监控）
  
  * OpenAPI / Swagger（文档）

* * *

4. 项目模块划分

---------

    root
    ├─ core             # 核心引擎：路由、策略、Query DSL、通用接口
    ├─ adapter-jpa      # JPA 执行器、实体同步、Repository 封装
    ├─ adapter-mybatis  # MyBatis 执行器、Mapper 管理、SQL 模板
    ├─ spring-starter   # Spring Boot Starter（自动装配与配置）
    ├─ examples         # 示例项目（Spring Boot 应用）
    ├─ docs             # 文档与设计说明
    └─ tests            # 集成测试 / 性能测试脚本

### 4.1 core（核心）

* `Query` / `Criteria` DSL 定义（支持链式构造、动态条件、分页、排序、投影、聚合）

* `Repository` 接口（统一的增删改查/查询方法）

* `ExecutionRouter`（路由器）：从 Query 决策到执行器

* `ExecutionPlan`：描述走 JPA 还是 MyBatis 的决策结果

* `Executors` 接口：JPA executor 与 MyBatis executor 的抽象

* `MappingRegistry`：实体字段与 DB 字段映射管理

* `Metrics` / `Instrumentation`：监控钩子

### 4.2 adapter-jpa

* 基于 Spring Data JPA 的执行器实现

* 将 Query 转换为 JPQL / Criteria 或 native SQL（可配置）

* JPA 专属优化（批量、延迟加载策略、实体状态管理）

### 4.3 adapter-mybatis

* 管理 MyBatis Mapper 文件与动态 SQL

* 提供从 Query 到 SQL 模板的转换器（可使用 OGNL / FreeMarker / Velocity 模板）

* 处理复杂映射（多表、嵌套结果集）

### 4.4 spring-starter

* 提供自动装配：路径扫描、事务管理、数据源绑定

* 提供配置项：路由策略开关、优先级规则、默认分页器

* * *

5. API 设计（示例）

-------------

### 5.1 Repository 接口（伪码）

    public interface UnifiedRepository<T, ID> {
        T save(T entity);
        Optional<T> findById(ID id);
        void deleteById(ID id);
    
        // 统一查询接口，Query 为 DSL 对象
        <R> Page<R> query(Query<T> query, Class<R> projection);
    
        // 针对需要强制走 MyBatis 的场景
        <R> Page<R> queryWithMyBatis(Query<T> query, Class<R> projection);
    }

### 5.2 Query DSL（伪代码）

    Query<User> q = Query.select(User.class)
        .columns("id","name","age")
        .where(gt("age", 18))
        .and(or(eq("province","ZJ"), eq("province","SH")))
        .orderBy(desc("createdAt"))
        .page(0, 20);
    
    repo.query(q, UserDto.class);

* * *

6. 路由策略（决策逻辑）

-------------

候选策略（可配置）：

1. **显式注解优先**：如果调用方给 Query 或方法标注 `@UseMyBatis`，则强制走 MyBatis。

2. **Query 复杂度分析**：根据 Query 的特性判定（例如包含 `group by`、`having`、复杂 join、多层嵌套子查询、窗口函数）→ MyBatis。

3. **Estimated Cost/Threshold**：简单条件（等值、范围、少量 join）→ JPA；大表或需手写 SQL 优化→ MyBatis。

4. **手工声明白名单/黑名单**：对特定 Repository 方法指定策略。

5. **Fallback**：JPA 执行失败且可重试 → 尝试 MyBatis（谨慎使用）。

> 推荐：默认使用策略 1 + 2 + 手工白名单。复杂度分析采用一套可扩展的规则引擎。

* * *

7. Entity 映射一致性处理

-----------------

* 要求 JPA 实体带上稳定的表/列映射注解（`@Table`/`@Column`），MappingRegistry 用这些元数据来生成 MyBatis 的 resultMap 或列名映射。

* 提供一个校验工具，在启动时检查 JPA 实体与 MyBatis 映射的一致性（字段缺失、类型不匹配）。

* 提供 MapStruct 的模板，自动生成 DTO / VO 映射代码。

* * *

8. 事务与并发

--------

* 使用 Spring 的 `PlatformTransactionManager` 进行统一事务控制，确保 JPA 与 MyBatis 在同一事务上下文中工作（同一 DataSource）。

* 跨数据源或分库场景需要更复杂的事务（分布式事务）— 初版建议不直接支持，作为扩展。

* 注意 Hibernate 的一级缓存/持久化上下文，在执行 MyBatis 更新后需要 `EntityManager#clear()` 或 `evict` 冲刷缓存，避免脏读。

* * *

9. 分页与排序

--------

* 统一 Pagination 接口（PageRequest / Page）与 Spring Data 对接。

* 对 MyBatis，支持 `RowBounds` 或 `PageHelper`（择一）进行物理分页。

* 对 JPA，使用 `Pageable`。

* * *

10. 配置项（示例）

-----------

    unified-persistence:
      default-strategy: AUTO  # AUTO, JPA, MYBATIS
      complexity-threshold: 3  # 自定义复杂度阈值
      mybatis:
        mapper-locations: classpath:/mappers/**/*.xml
      jpa:
        packages-to-scan: com.example.domain

* * *

11. 安全性与审计

----------

* 提供 SQL 审计钩子（记录被执行的 SQL 与参数），便于排查性能问题。

* 对任意通过 MyBatis 执行的 SQL 做白名单或准入校验（避免危险 SQL）。

* 支持绑定用户 ID / trace-id 到 SQL 参数，便于审计。

* * *

12. 示例流程（查询）

------------

1. 业务调用 `unifiedRepo.query(query)`。

2. `ExecutionRouter` 分析 `query`：复杂度、注解、黑白名单。

3. 选择执行器：JPAExecutor 或 MyBatisExecutor。

4. 执行器执行并返回结果；若是 MyBatisExecutor，则通过 MappingRegistry 将结果映射回实体/DTO。

5. 返回并记录监控埋点。

* * *

13. 开发计划（迭代式路线）

---------------

**MVP（4-6 周）**

* 结构骨架（core + adapter-jpa + adapter-mybatis）

* 简单 Query DSL 与自动路由（注解触发 + 简单规则）

* Spring Boot Starter 自动装配

* 单元测试 + 集成测试（H2 / MySQL）

**V1（6-10 周）**

* 引入复杂度分析引擎

* MappingRegistry 与启动校验

* 分页、排序、投影支持

* 基本 SQL 审计

**V2（长期）**

* 可视化 SQL 调试工具（展示路由决策、执行 plan）

* 性能优化（缓存、预编译 SQL 模板）

* 多数据源 / 分库支持与分布式事务适配（可选）

* * *

14. 风险与应对

---------

* **风险：实体映射不一致** → 启动校验、自动生成映射提示。

* **风险：事务隔离问题** → 严格测试跨执行器更新场景，使用 EntityManager flush/clear。

* **风险：路由误判导致性能问题** → 提供显式注解覆盖与人工白名单。

* **风险：学习成本** → 提供示例与迁移指南。

* * *

15. CI/CD 与质量保障

---------------

* 强制集成测试（Testcontainers）覆盖关键场景（并发、事务、复杂 join）。

* 性能基准测试（基于真实生产数据抽样）。

* 代码生成/映射变更触发 PR 检查（映射差异阻断合并）。

* * *

16. 附录：设计决策备忘

-------------

* 优先保证 `最小惊讶` 原则：默认情况下不改变现有 JPA/Mapper 行为；仅在封装层追加决策逻辑。

* 推荐在业务侧通过注解或 Query 中强制指定策略（可读性最高）。

* 初期不要触及分布式事务，重点保证单 DataSource 下的一致性与性能。

* * *

如果你愿意，我可以把文档继续扩展为：

* 详细的类图（UML）与序列图

* Query DSL 的 Java 接口与实现草稿

* 一个最小可运行的样例工程（Spring Boot demo）



17. 依赖
    
    <img title="" src="file:///C:/Users/zhzss/Pictures/Typedown/4b80dd97-ff3c-4b6e-a33c-a756b210539a.png" alt="4b80dd97-ff3c-4b6e-a33c-a756b210539a" style="zoom:50%;">


