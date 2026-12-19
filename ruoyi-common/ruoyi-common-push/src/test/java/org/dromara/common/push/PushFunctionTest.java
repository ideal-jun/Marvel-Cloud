package org.dromara.common.push;

import org.dromara.common.push.config.MessageAutoConfiguration;
import org.dromara.common.push.controller.SseController;
import org.dromara.common.push.core.PushSessionManager;
import org.dromara.common.push.core.SseEmitterSessionManager;
import org.dromara.common.push.listener.MessageTopicListener;
import org.dromara.common.push.properties.MessageProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;

@DisplayName("common-push 功能单元测试")
class PushFunctionTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(MessageAutoConfiguration.class))
        .withBean(ScheduledExecutorService.class, () -> mock(ScheduledExecutorService.class));

    @Test
    @DisplayName("默认只启用 SSE 并绑定连接配置")
    void shouldUseSseByDefault() {
        runner.withPropertyValues("message.path=/message", "message.sse-timeout=3500", "message.heartbeat-interval=15")
            .run(context -> {
                assertThat(context).hasSingleBean(PushSessionManager.class)
                    .hasSingleBean(SseController.class).hasSingleBean(MessageTopicListener.class);
                assertThat(context.getBean(PushSessionManager.class)).isInstanceOf(SseEmitterSessionManager.class);
                MessageProperties properties = context.getBean(MessageProperties.class);
                assertEquals("/message", properties.getPath());
                assertEquals(3500L, properties.getSseTimeout());
                assertEquals(15L, properties.getHeartbeatInterval());
            });
    }

    @Test
    @DisplayName("禁用消息推送时不注册 SSE 连接和 Redis 监听器")
    void shouldDisablePush() {
        runner.withPropertyValues("message.enabled=false").run(context ->
            assertThat(context).doesNotHaveBean(PushSessionManager.class)
                .doesNotHaveBean(SseController.class).doesNotHaveBean(MessageTopicListener.class));
    }

    @Test
    @DisplayName("旧 SSE 回调不移除重连后的新连接")
    @SuppressWarnings("unchecked")
    void shouldKeepReplacementEmitterWhenOldConnectionCompletes() {
        ScheduledExecutorService scheduler = mock(ScheduledExecutorService.class);
        SseEmitterSessionManager manager = new SseEmitterSessionManager(scheduler, new MessageProperties());
        Map<Long, Map<String, SseEmitter>> sessions =
            (Map<Long, Map<String, SseEmitter>>) ReflectionTestUtils.getField(SseEmitterSessionManager.class, "USER_TOKEN_EMITTERS");
        long userId = 999_999L;
        String token = "replacement-test";
        SseEmitter oldEmitter = new SseEmitter();
        SseEmitter newEmitter = new SseEmitter();
        sessions.put(userId, new ConcurrentHashMap<>(Map.of(token, newEmitter)));
        try {
            ReflectionTestUtils.invokeMethod(manager, "removeEmitter", userId, token, oldEmitter);
            assertEquals(newEmitter, sessions.get(userId).get(token));

            ReflectionTestUtils.invokeMethod(manager, "removeEmitter", userId, token, newEmitter);
            assertFalse(sessions.containsKey(userId));
        } finally {
            sessions.remove(userId);
        }
    }
}
