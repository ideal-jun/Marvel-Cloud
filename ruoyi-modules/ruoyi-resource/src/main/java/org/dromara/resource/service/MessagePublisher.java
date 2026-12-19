package org.dromara.resource.service;

import cn.hutool.core.bean.BeanUtil;
import lombok.RequiredArgsConstructor;
import org.dromara.common.push.dto.PushPayloadDTO;
import org.dromara.common.push.helper.PushHelper;
import org.dromara.resource.api.MessageApi.PublishMessagePayloadRequest;
import org.dromara.resource.api.domain.MessagePayload;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 消息服务
 *
 * @author Lion Li
 */
@RequiredArgsConstructor
@Service
public class MessagePublisher {

    private final ISysMessageService sysMessageService;

    public void publishMessagePayload(PublishMessagePayloadRequest request) {
        List<Long> userIds = request.userIds();
        MessagePayload payload = request.payload();
        PushPayloadDTO pushPayload = BeanUtil.copyProperties(payload, PushPayloadDTO.class);
        PushHelper.publishMessage(userIds, sysMessageService.storeUsers(userIds, pushPayload));
    }

    public void publishAllPayload(MessagePayload payload) {
        PushPayloadDTO pushPayload = BeanUtil.copyProperties(payload, PushPayloadDTO.class);
        PushHelper.publishAll(sysMessageService.storeAll(pushPayload));
    }

}
