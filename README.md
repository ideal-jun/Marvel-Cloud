# Marvel-Cloud

基于 Spring Boot 和 Spring Cloud 的后台管理系统。后端使用 Java 21，业务代码位于 `com.marvel`，Maven 根坐标为 `com.marvel:marvel-cloud`。

| 服务 | 默认端口 | 职责 |
| --- | ---: | --- |
| marvel-gateway | 8080 | 网关路由和登录校验 |
| marvel-auth | 9210 | 密码登录、验证码和会话 |
| marvel-system | 9201 | 用户、角色、菜单和系统配置 |
| marvel-resource | 9204 | 文件、消息和 SSE |
| marvel-workflow | 9205 | 工作流 |

## 本地运行

1. 准备 JDK 21、MySQL、Redis、Nacos 和所需的对象存储服务。新建数据库时导入 [系统脚本](script/sql/marvel-cloud.sql) 和 [工作流脚本](script/sql/marvel-workflow.sql)。已有数据库请先核对版本，避免重复初始化。
2. 按 [Nacos 配置说明](script/config/nacos/README.md) 发布七个 YAML 文件。按环境设置连接信息和密钥。`application-common.yml` 的 `marvel.name` 控制登录欢迎语和接口文档名称。
3. 在项目根目录执行 `./mvnw -Pdev clean package`。Windows 使用 `.\mvnw.cmd -Pdev clean package`。
4. 分别启动五个服务的可执行 JAR。系统、资源和工作流位于 `marvel-modules`，认证和网关位于根目录。例如 `java -jar marvel-modules/marvel-system/target/marvel-system.jar`。
5. 在 Nacos 确认五个实例健康。通过网关访问 `GET /auth/code` 验证验证码接口。

## 环境配置与初始化

- MySQL 分别建立 `marvel-cloud` 和 `marvel-workflow` 两个库，使用 utf8mb4。将同名 SQL 导入对应库。已有数据先备份，导入新库并核对行数后再切换 Nacos 数据源。
- 使用 Docker Compose 时，将 [环境变量示例](script/docker/.env.example) 复制为同目录的 `.env`，填入独立密码与 Nacos 认证参数。Redis 由 Compose 注入密码，单独启动时也要配置认证。
- Nacos 模板中的占位符由 Java 进程解析。Compose 为容器注入变量。本地启动 Java 时需提供对应环境变量，或在受控环境中发布已填好连接参数的配置。不要将真实凭据提交到仓库。
- 新建 MinIO 存储桶 `marvel`，按业务需要设置访问策略。使用有效凭据替换 `sys_oss_config` 中 MinIO 的 `CHANGE_ME`，确认服务端点和访问域名正确后启动资源服务。迁移已有存储时先复制对象，再核对文件 URL 和权限。

## 服务间 HTTP 调用

在 `marvel-api` 的 HTTP Interface 中声明调用方需要的方法。服务端由业务 Controller 提供对应路由，调用方通过 Nacos 服务名直连，无需网关前缀。例如前端调用 `/system/config/configKey/{configKey}`，`ConfigApi` 直接调用 `/config/configKey/{configKey}`。两者共用同一个 Controller 方法和 `R<T>` 响应。调用方通过 `checkedData()` 检查业务状态并取值，避免把业务错误当成空结果。

- 网关和 HTTP Interface 使用 Sa-Token 的 Same-Token，业务服务统一校验，用户权限由原有权限注解控制。所有服务共享信任，Same-Token 不区分网关和具体调用方。
- 登录密码由 System 完成 BCrypt 比对，响应和登录会话均不包含密码哈希。服务之间传输登录凭据，部署时使用受保护的内网和 TLS。
- 网关通配路由覆盖服务方法，文档中的隐藏标记仅用于控制展示。部署前应确认网关开放范围，防止普通账号访问管理操作。

## 配套前端

[Marvel Admin Vuetify](https://github.com/ideal-jun/marvel-admin-vuetify) 通过网关访问系统管理、资源和工作流服务。前后端联调步骤见[启动与运维指南](https://github.com/ideal-jun/marvel-admin-vuetify/blob/codex/trim-cloud/docs/operations.md)。

## 开源许可

Marvel-Cloud 采用 [MIT 许可](LICENSE)。分发时请保留许可证中的全部版权声明。
