# 将此文件夹下所有配置文件内容复制到 `nacos` 对应的配置中

## 内部 HTTP 调用

应用通过 Spring HTTP Interface 和 RestClient 调用服务，服务名由 Nacos 解析。
在 application-common.yml 管理连接、读取超时和负载均衡。写请求不自动重试。
在 application-common.yml 开启 sa-token.check-same-token。网关和 HTTP Interface 自动添加 Same-Token，子服务统一校验。共享 Redis，限制子服务端口访问，使用 TLS 保护登录凭据。

### 增加接口

由业务 Controller 定义唯一的业务路径。需要跨服务调用时，在 ruoyi-api 对应的 XxxApi 中按需声明同一请求方式、路径、参数和 R<T> 响应。
共享的 BO、VO 放在 API 模块。持久化实体、Mapper 和导出逻辑留在业务模块。
消费者在 HttpClientConfiguration 中按服务分组注册，使用 checkedData() 检查业务结果。字符串响应使用 R.data(value)，避免 R.ok(String) 将值当作提示信息。

- 通用接口复用现有的权限检查和数据范围。有用户会话时透传授权头，目标服务从共享会话恢复用户。
- @Hidden 只从 OpenAPI 隐藏方法。网关转发与服务直连使用相同的 Same-Token，通配路由下已登录用户也可访问没有业务权限限制的方法。
- 服务身份不会跳过通用接口的用户权限检查。后台任务不伪造用户会话。
