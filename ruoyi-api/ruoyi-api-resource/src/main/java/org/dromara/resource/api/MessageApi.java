package org.dromara.resource.api;

import org.dromara.common.core.domain.R;
import org.dromara.common.core.enums.PushSourceEnum;
import org.dromara.common.core.enums.PushTypeEnum;
import org.dromara.resource.api.domain.MessagePayload;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.List;

/**
 * 消息服务
 *
 * @author Lion Li
 */
@HttpExchange
public interface MessageApi {

    /**
     * 发送消息
     *
     * @param sessionKey session主键 一般为用户id
     * @param message    消息文本
     */
    default void publishMessage(List<Long> sessionKey, String message) {
        publishMessagePayload(sessionKey, MessagePayload.of(PushTypeEnum.MESSAGE, PushSourceEnum.BACKEND, message, null));
    }

    /**
     * 发布指定用户的结构化消息
     *
     * @param userIds 用户ID列表
     * @param payload 推送体
     */
    default void publishMessagePayload(List<Long> userIds, MessagePayload payload) {
        publishMessagePayload(new PublishMessagePayloadRequest(userIds, payload)).checkedData();
    }

    record PublishMessagePayloadRequest(List<Long> userIds, MessagePayload payload) {
    }

    @PostExchange("/message/publishMessagePayload")
    R<Void> publishMessagePayload(@RequestBody PublishMessagePayloadRequest request);

    /**
     * 发布订阅的消息(群发)
     *
     * @param message 消息内容
     */
    default void publishAll(String message) {
        publishAllPayload(MessagePayload.of(PushTypeEnum.MESSAGE, PushSourceEnum.BACKEND, message, null)).checkedData();
    }

    /**
     * 发布广播结构化消息
     *
     * @param payload 推送体
     */
    @PostExchange("/message/publishAllPayload")
    R<Void> publishAllPayload(@RequestBody MessagePayload payload);

}
