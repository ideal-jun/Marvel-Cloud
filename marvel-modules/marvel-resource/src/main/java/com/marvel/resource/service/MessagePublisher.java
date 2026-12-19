package com.marvel.resource.service;

import cn.hutool.core.bean.BeanUtil;
import lombok.RequiredArgsConstructor;
import com.marvel.common.push.dto.PushPayloadDTO;
import com.marvel.common.push.helper.PushHelper;
import com.marvel.resource.api.MessageApi.PublishMessagePayloadRequest;
import com.marvel.resource.api.domain.MessagePayload;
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
