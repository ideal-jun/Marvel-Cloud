---
name: backend-cloud
description: 处理 Marvel-Cloud 的 HTTP Interface、网关、认证和 Nacos 配置。
---

先读 `.codex/skills/marvel-cloud-ai-coding/references/cloud.md`。

## 服务间调用

- 先读 `marvel-api-*` 的 HTTP Interface、提供方业务 Controller、调用方的 `HttpClientConfiguration` 和调用点。参考 `ClientApi` 与认证服务的登录流程。
- 复用业务路径、请求参数和返回对象。网关路径包含服务前缀，直连路径以业务 Controller 的映射为准。检查调用方对 `R<T>` 业务错误的处理。
- 通过 `@ImportHttpServices` 注册客户端，分组与 Nacos 服务名一致。检查 `marvel-common-http` 的负载均衡、Same-Token 和超时配置。业务服务仍需校验用户权限。
- 共享契约放在 `marvel-api`，业务实现留在提供方。避免跨服务引用 Mapper、实体或内部实现。批量场景避免逐条发起 HTTP 请求。
- 跨服务写入考虑部分成功、幂等和补偿。检查文件、消息和工作流等副作用，避免盲目重试。

## 配置与验证

- 核对 `script/config/nacos` 的公共配置、服务 Data ID 和网关路由。保持外部路径、认证行为与前端调用一致。
- 构建受影响的消费者和提供方，验证注册健康、网关访问、服务间调用和异常返回。避免在日志、文档或测试中输出凭据。
