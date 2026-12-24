# AI 协作记录模板

| 时间 | 工具 | 目的 | 提示要点 | 产出摘要 | 采纳与修改情况 |
| --- | --- | --- | --- | --- | --- |
| 2026-12-22 09:00 | CodeBuddy | 明确题目范围与技术栈约束 | Java EE 8、Servlet+JSP+JDBC、Tomcat 9、MySQL 8、Bootstrap 5、禁用 Spring Boot | 形成分层架构与三角色功能清单 | 采纳，未修改 |
| 2026-12-22 09:40 | CodeBuddy | 设计数据库表结构与索引 | 10 张指定表、唯一约束、DECIMAL 金额、创建/更新时间、状态码中文说明、测试数据 | 生成 `sql/init.sql`，含 2 景区/6 票种/5 用户/5 订单/核销记录/导览数据 | 采纳；公告表因需支持 `scenic_id=0` 全站范围，取消了外键约束 |
| 2026-12-22 10:20 | CodeBuddy | 设计预约与核销并发方案 | 库存扣减、超卖、重复提交、重复核销、事务回滚 | 选择「行锁 + 条件原子 UPDATE」与「整单核销」，并在服务层实现事务 | 采纳，补充了整单核销理由说明 |
| 2026-12-22 11:00 | CodeBuddy | 实现 DAO / Service 层 | PreparedStatement、参数化动态条件、分页、结果映射 | 完成 8 个 DAO、8 个 Service | 采纳；将管理员审核状态更新拆为非事务 DAO 方法，避免空 Connection |
| 2026-12-22 11:40 | CodeBuddy | 实现 Controller / Filter / Listener | 权限拦截、PRG 重定向、统一 JSON 错误格式、一次性令牌 | 完成 22 个 Servlet、2 个 Filter、1 个 Listener | 采纳；原 `WebUtil.encode` 使用 Java 10 API，按 Java 8 兼容性改写 |
| 2026-12-22 12:20 | CodeBuddy | 实现 JSP 页面与统一布局 | Bootstrap 5、导航栏、表格、表单、分页、闪存提示 | 完成 18 个 JSP + 3 个公共片段 + site.css | 采纳；静态包含导致标签库作用域冲突，改为在宿主页面统一声明 taglib |
| 2026-12-22 13:00 | CodeBuddy | 编译与预编译验证 | Maven 编译、Tomcat 9 Jasper 预编译 JSP | Java 编译通过；23 个 JSP 全部预编译通过 | 采纳，无残留错误 |

使用说明：复制上表即可继续追加新的协作记录；「采纳与修改情况」需写明是否采纳以及具体改动原因。
