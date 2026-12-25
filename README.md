# 景区门票预约与导览系统

> Java EE 课程设计 · 基于 **Servlet + JSP + JDBC** 的 B/S 架构 Web 应用
> 学号：24110741001　姓名：卢大倩

系统面向游客、景区管理员和核销工作人员三类角色，覆盖景区浏览、门票预约、订单与库存管理、扫码/核销码核销、导览路线与公告、运营统计等完整业务闭环。

## 技术栈

| 层次 | 技术 |
| --- | --- |
| 前端 | JSP、JSTL、Bootstrap 5、原生 JavaScript/AJAX |
| 控制层 | Java Servlet（`@WebServlet` 注解配置）、Filter、Listener |
| 业务层 | Service 类，编程式事务（`Connection#setAutoCommit(false)`） |
| 数据访问 | JDBC、`PreparedStatement`、`SELECT ... FOR UPDATE` 行锁、条件原子更新 |
| 数据库 | MySQL 8.x（库名 `scenic_ticket`，字符集 `utf8mb4`） |
| 容器 | Tomcat 9（Servlet 4.0 / JSP 2.3） |
| 构建 | Maven，打包为 `scenic-ticket.war` |
| JDK | 1.8+ |

> 本项目不使用 Spring / Spring Boot，严格遵循 Java EE 8 原生规范。

## 角色与测试账号

执行 `sql/init.sql` 后，以下账号密码统一为 `123456`（数据库中仅保存加盐 SHA-256 哈希）：

| 角色 | 账号 | 说明 |
| --- | --- | --- |
| 游客 | `tourist` / `tourist2` | 浏览、预约、取消、查看核销码与导览 |
| 管理员 | `admin` | 景区、票种、订单、核销记录、导览、公告与统计 |
| 核销员 | `staff` | 青岚山风景区核销端 |
| 核销员 | `staff2` | 碧水湖湿地公园核销端 |

## 快速开始

1. 安装 JDK 8+、Maven 3.6+、MySQL 8、Tomcat 9。
2. 初始化数据库：

   ```bash
   mysql -u root -p < sql/init.sql
   ```

   脚本会自动创建 `scenic_ticket` 库、10 张表及完整测试数据。
3. 按本机环境修改数据库连接配置 `src/main/resources/db.properties`：

   ```properties
   db.url=jdbc:mysql://localhost:3306/scenic_ticket?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
   db.username=root
   db.password=你的MySQL密码
   ```

4. 打包：

   ```bash
   mvn clean package
   ```

   生成 `target/scenic-ticket.war`。
5. 将 WAR 复制到 `$CATALINA_HOME/webapps/` 并启动 Tomcat 9；或在 IDE 中将项目作为 Maven Web 项目部署，应用上下文保持 `/scenic-ticket`。
6. 浏览器访问：

   ```text
   http://localhost:8080/scenic-ticket/
   ```

## 目录结构

```text
scenic-ticket/
├─ pom.xml                         # Maven 依赖与 WAR 打包配置
├─ sql/init.sql                    # 建库建表、索引外键、初始化数据
├─ docs/
│  ├─ 需求文档.md                   # 需求规格说明书
│  ├─ 架构与数据库文档.md            # 系统架构与数据库设计说明
│  ├─ 项目交付说明.md                # 交付摘要、测试用例与运行说明
│  └─ AI协作记录模板.md             # 开发阶段 AI 协作原始记录
├─ AI_LOG.md                       # AI 辅助开发与整改记录
└─ src/main/
   ├─ resources/db.properties      # 数据库连接配置
   ├─ java/com/lab/scenic/
   │  ├─ controller/               # 22 个 Servlet，请求入口
   │  ├─ service/                  # 业务逻辑与事务边界
   │  ├─ dao/                      # 数据访问（参数化 SQL、行锁、分页）
   │  ├─ entity/                   # 实体类
   │  ├─ dto/                      # Result / Page / BookingForm
   │  ├─ filter/                   # 编码过滤器、登录与权限过滤器
   │  ├─ listener/                 # 启动初始化监听器
   │  └─ util/                     # 数据库、密码、编号、校验、JSON 等工具
   └─ webapp/
      ├─ index.jsp / login.jsp / register.jsp / error.jsp
      ├─ css/site.css、images/
      ├─ WEB-INF/web.xml
      └─ WEB-INF/views/            # user / admin / staff 三套页面与公共片段
```

## 核心设计要点

- **并发不超卖**：预约下单在同一事务内先 `SELECT ... FOR UPDATE` 锁定票种行，再执行带库存条件的原子更新 `UPDATE ticket_type SET stock=stock-? WHERE id=? AND stock>=?`，影响行数为 0 即回滚并提示库存不足。
- **取消回补库存**：取消订单时锁定订单，校验归属、状态与游览日期后，在同一事务内恢复库存并同步订单、明细状态。
- **整单核销**：一张订单对应一种票、多张同日门票，核销码唯一标识整单；核销事务内校验景区归属、订单状态与游览日期，写核销记录并更新状态，数据库唯一约束保证不可重复核销。
- **防重复提交**：预约表单使用一次性令牌，提交后立即失效；写操作成功后采用 PRG（Post/Redirect/Get）重定向。
- **统一错误处理**：AJAX 请求返回 `{code,message,data}` JSON（400/401/403/500），普通表单请求重定向并通过 Session 闪存显示中文提示。
- **安全**：密码使用随机盐 + SHA-256 哈希存储；全部 SQL 使用 `PreparedStatement`；`AuthFilter` 统一拦截未登录与跨角色访问；会话 Cookie 设置 `HttpOnly`。

## 文档索引

- [需求文档](docs/需求文档.md)
- [架构与数据库文档](docs/架构与数据库文档.md)
- [项目交付说明](docs/项目交付说明.md)
- [AI 辅助开发记录](AI_LOG.md)
- [数据库脚本](sql/init.sql)
- [课程设计报告](景区门票预约与导览系统-课程设计报告.docx)
- [答辩 PPT](景区门票预约与导览系统答辩.pptx)

## 常见问题（FAQ）

1. **启动报数据库连接失败 / `Access denied for user 'root'`**
   先确认 MySQL 8 已启动，并已执行 `sql/init.sql`；再检查 `src/main/resources/db.properties` 中的 `db.username`、`db.password`、`db.url`（端口、库名、时区 `serverTimezone=Asia/Shanghai`）是否与本机一致。可从 `db.properties.example` 复制一份再修改。

2. **执行 init.sql 后中文乱码**
   脚本使用 `utf8mb4`。用命令行导入时指定字符集：`mysql -u root -p --default-character-set=utf8mb4 < sql/init.sql`；图形客户端请确认连接编码为 `utf8mb4`。

3. **JDK 版本说明 / 编译报 source 版本警告**
   `pom.xml` 的编译目标为 Java 8（`maven.compiler.source/target=1.8`），在 JDK 8～21 上均可编译；使用较高版本 JDK（如 JDK 24）时可能提示 source 8 已过时的警告，不影响打包运行。若需消除警告，可在 IDEA 中将 Project SDK 与 Maven Runner JRE 设为 JDK 8/11/17。

4. **访问 404 或样式丢失**
   应用上下文必须与链接一致，打包名为 `scenic-ticket.war`，正确地址是 `http://localhost:8080/scenic-ticket/`。页面静态资源均通过 `${pageContext.request.contextPath}` 引用，请勿把上下文改成 `/` 后又用固定相对路径。

5. **Tomcat 版本要求**
   使用 Tomcat 9（Servlet 4.0 / JSP 2.3）。Tomcat 10+ 的包名由 `javax.*` 改为 `jakarta.*`，与本项目不兼容，请勿直接使用。

6. **测试账号无法登录**
   确认 `init.sql` 已完整执行，账号为 `admin`、`staff`、`staff2`、`tourist`、`tourist2`，密码统一为 `123456`（数据库仅存加盐哈希）。

7. **如何重新初始化演示数据**
   重新执行 `sql/init.sql` 即可：脚本会先 `DROP` 再建表并写入初始数据，注意这会清空原有业务数据。
