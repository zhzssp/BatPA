# JPA

## Advantage

1. 简单SQL极其简单，并且性能与mybatis几乎没有差异

2. ORM抽象数据库差异，底层的Hibernate自动根据数据库方言生成SQL语句，可移植性较高

3. 自动管理实体关系 -- 映射关系、外键、中间表

## Drawback

1. 复杂SQL可控性低、性能相对较低
   
   

# Mybatis

## Advantage

1. 支持自由书写所有的SQL语句，在复杂情况下可控性极高

## Drawback

1. 较为接近数据库层，用于直接书写并执行符合对应数据库特性的语句，可移植性较低
2. 无法级联操作，需要手动编写多条的SQL语句来完成同样的效果。
   
   

扩展优势
========

除了前面总结的优缺点，还可以考虑：

* **缓存能力**：
  
  * JPA：二级缓存、查询缓存
  
  * MyBatis-Plus：手动集成 Redis 等缓存

* **动态 SQL 构造能力**：
  
  * JPA Criteria API / Specification → 可动态构建对象查询，但复杂度高
  
  * MyBatis-Plus LambdaQueryWrapper → 动态 SQL 更直观

* **事务处理**：
  
  * JPA 自动级联事务
  
  * MyBatis-Plus 需要手动控制多语句事务

* **可测试性**：
  
  * JPA 可以直接使用对象 Mock 测试
  
  * MyBatis-Plus 更贴近数据库
