# 将此文件夹下所有配置文件内容复制到 `nacos` 对应的配置中

## 服务命名与升级

在 public 命名空间的 DEFAULT_GROUP 发布 application-common.yml、datasource.yml 和五个服务配置。服务名为 marvel-gateway、marvel-auth、marvel-system、marvel-resource、marvel-workflow，各自的 Data ID 为服务名加 .yml。

从旧版本升级时，先备份现有配置，保留环境中的连接信息和密钥。同步更新公共配置中的包扫描路径、HTTP 客户端分组和网关路由，再切换五个服务。前端访问路径保持不变。

Redis 使用 marvel 前缀隔离带有旧 Java 类名的缓存，用户需重新登录。已导入自定义工作流的环境还需检查监听器和服务任务保存的全限定类名。

## 内部 HTTP 调用

应用通过 Spring HTTP Interface 和 RestClient 调用服务，服务名由 Nacos 解析。
在 application-common.yml 管理连接、读取超时和负载均衡。写请求不自动重试。
在 application-common.yml 开启 sa-token.check-same-token。网关和 HTTP Interface 自动添加 Same-Token，子服务统一校验。共享 Redis，限制子服务端口访问，使用 TLS 保护登录凭据。

### 增加接口

由业务 Controller 定义唯一的业务路径。需要跨服务调用时，在 marvel-api 对应的 XxxApi 中按需声明同一请求方式、路径、参数和 R<T> 响应。
共享的 BO、VO 放在 API 模块。持久化实体、Mapper 和导出逻辑留在业务模块。
消费者在 HttpClientConfiguration 中按服务分组注册，使用 checkedData() 检查业务结果。字符串响应使用 R.data(value)，避免 R.ok(String) 将值当作提示信息。

- 通用接口复用现有的权限检查和数据范围。有用户会话时透传授权头，目标服务从共享会话恢复用户。
- @Hidden 只从 OpenAPI 隐藏方法。网关转发与服务直连使用相同的 Same-Token，通配路由下已登录用户也可访问没有业务权限限制的方法。
- 服务身份不会跳过通用接口的用户权限检查。后台任务不伪造用户会话。
