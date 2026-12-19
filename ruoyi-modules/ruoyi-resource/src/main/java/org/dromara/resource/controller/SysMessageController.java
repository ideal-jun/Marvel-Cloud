package org.dromara.resource.controller;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.dromara.resource.api.MailApi.SendRequest;
import org.dromara.resource.api.MessageApi.PublishMessagePayloadRequest;
import org.dromara.resource.api.SmsApi.DelayMessageByPhoneAndMessageAndDelayedTimeRequest;
import org.dromara.resource.api.SmsApi.DelayMessageByPhoneAndTemplateIdAndMessagesAndDelayedTimeRequest;
import org.dromara.resource.api.SmsApi.DelayMessageTextingByPhonesAndMessageAndDelayedTimeRequest;
import org.dromara.resource.api.SmsApi.DelayMessageTextingByPhonesAndTemplateIdAndMessagesAndDelayedTimeRequest;
import org.dromara.resource.api.SmsApi.MessageTextingByPhonesAndMessageRequest;
import org.dromara.resource.api.SmsApi.MessageTextingByPhonesAndTemplateIdAndMessagesRequest;
import org.dromara.resource.api.SmsApi.SendMessageAsyncByPhoneAndMessageRequest;
import org.dromara.resource.api.SmsApi.SendMessageAsyncByPhoneAndTemplateIdAndMessagesRequest;
import org.dromara.resource.api.SmsApi.SendMessageByPhoneAndMessageRequest;
import org.dromara.resource.api.SmsApi.SendMessageByPhoneAndMessagesRequest;
import org.dromara.resource.api.SmsApi.SendMessageByPhoneAndTemplateIdAndMessagesRequest;
import org.dromara.resource.api.domain.MessagePayload;
import org.dromara.resource.api.domain.SmsResult;
import org.dromara.resource.domain.vo.SysMessageBoxVo;
import org.dromara.resource.service.ISysMessageService;
import org.dromara.resource.service.MailDeliveryService;
import org.dromara.resource.service.MessagePublisher;
import org.dromara.resource.service.SmsDeliveryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 消息记录控制器
 *
 * @author Lion Li
 */
@RequiredArgsConstructor
@RestController
public class SysMessageController extends BaseController {

    private final ISysMessageService messageService;
    private final MailDeliveryService mailDeliveryService;
    private final MessagePublisher messagePublisher;
    private final SmsDeliveryService smsDeliveryService;

    @GetMapping("/message/box")
    public R<SysMessageBoxVo> getBox() {
        return R.ok(messageService.queryMessageBox(LoginHelper.getUserId()));
    }

    @Hidden
    @PostMapping("/message/publishMessagePayload")
    public R<Void> publishMessagePayload(@RequestBody PublishMessagePayloadRequest request) {
        messagePublisher.publishMessagePayload(request);
        return R.ok();
    }

    @Hidden
    @PostMapping("/message/publishAllPayload")
    public R<Void> publishAllPayload(@RequestBody MessagePayload payload) {
        messagePublisher.publishAllPayload(payload);
        return R.ok();
    }

    @Hidden
    @PostMapping("/mail/send")
    public R<Void> send(@RequestBody SendRequest request) {
        mailDeliveryService.send(request);
        return R.ok();
    }

    @Hidden
    @PostMapping("/sms/sendMessageByPhoneAndMessage")
    public R<SmsResult> sendMessageByPhoneAndMessage(@RequestBody SendMessageByPhoneAndMessageRequest request) {
        return R.data(smsDeliveryService.sendMessage(request));
    }

    @Hidden
    @PostMapping("/sms/sendMessageByPhoneAndMessages")
    public R<SmsResult> sendMessageByPhoneAndMessages(@RequestBody SendMessageByPhoneAndMessagesRequest request) {
        return R.data(smsDeliveryService.sendMessage(request));
    }

    @Hidden
    @PostMapping("/sms/sendMessageByPhoneAndTemplateIdAndMessages")
    public R<SmsResult> sendMessageByPhoneAndTemplateIdAndMessages(@RequestBody SendMessageByPhoneAndTemplateIdAndMessagesRequest request) {
        return R.data(smsDeliveryService.sendMessage(request));
    }

    @Hidden
    @PostMapping("/sms/messageTextingByPhonesAndMessage")
    public R<SmsResult> messageTextingByPhonesAndMessage(@RequestBody MessageTextingByPhonesAndMessageRequest request) {
        return R.data(smsDeliveryService.messageTexting(request));
    }

    @Hidden
    @PostMapping("/sms/messageTextingByPhonesAndTemplateIdAndMessages")
    public R<SmsResult> messageTextingByPhonesAndTemplateIdAndMessages(@RequestBody MessageTextingByPhonesAndTemplateIdAndMessagesRequest request) {
        return R.data(smsDeliveryService.messageTexting(request));
    }

    @Hidden
    @PostMapping("/sms/sendMessageAsyncByPhoneAndMessage")
    public R<Void> sendMessageAsyncByPhoneAndMessage(@RequestBody SendMessageAsyncByPhoneAndMessageRequest request) {
        smsDeliveryService.sendMessageAsync(request);
        return R.ok();
    }

    @Hidden
    @PostMapping("/sms/sendMessageAsyncByPhoneAndTemplateIdAndMessages")
    public R<Void> sendMessageAsyncByPhoneAndTemplateIdAndMessages(@RequestBody SendMessageAsyncByPhoneAndTemplateIdAndMessagesRequest request) {
        smsDeliveryService.sendMessageAsync(request);
        return R.ok();
    }

    @Hidden
    @PostMapping("/sms/delayMessageByPhoneAndMessageAndDelayedTime")
    public R<Void> delayMessageByPhoneAndMessageAndDelayedTime(@RequestBody DelayMessageByPhoneAndMessageAndDelayedTimeRequest request) {
        smsDeliveryService.delayMessage(request);
        return R.ok();
    }

    @Hidden
    @PostMapping("/sms/delayMessageByPhoneAndTemplateIdAndMessagesAndDelayedTime")
    public R<Void> delayMessageByPhoneAndTemplateIdAndMessagesAndDelayedTime(@RequestBody DelayMessageByPhoneAndTemplateIdAndMessagesAndDelayedTimeRequest request) {
        smsDeliveryService.delayMessage(request);
        return R.ok();
    }

    @Hidden
    @PostMapping("/sms/delayMessageTextingByPhonesAndMessageAndDelayedTime")
    public R<Void> delayMessageTextingByPhonesAndMessageAndDelayedTime(@RequestBody DelayMessageTextingByPhonesAndMessageAndDelayedTimeRequest request) {
        smsDeliveryService.delayMessageTexting(request);
        return R.ok();
    }

    @Hidden
    @PostMapping("/sms/delayMessageTextingByPhonesAndTemplateIdAndMessagesAndDelayedTime")
    public R<Void> delayMessageTextingByPhonesAndTemplateIdAndMessagesAndDelayedTime(@RequestBody DelayMessageTextingByPhonesAndTemplateIdAndMessagesAndDelayedTimeRequest request) {
        smsDeliveryService.delayMessageTexting(request);
        return R.ok();
    }

    @Hidden
    @PostMapping("/sms/addBlacklistByPhone")
    public R<Void> addBlacklistByPhone(@RequestBody String phone) {
        smsDeliveryService.addBlacklist(phone);
        return R.ok();
    }

    @Hidden
    @PostMapping("/sms/addBlacklistByPhones")
    public R<Void> addBlacklistByPhones(@RequestBody List<String> phones) {
        smsDeliveryService.addBlacklist(phones);
        return R.ok();
    }

    @Hidden
    @PostMapping("/sms/removeBlacklistByPhone")
    public R<Void> removeBlacklistByPhone(@RequestBody String phone) {
        smsDeliveryService.removeBlacklist(phone);
        return R.ok();
    }

    @Hidden
    @PostMapping("/sms/removeBlacklistByPhones")
    public R<Void> removeBlacklistByPhones(@RequestBody List<String> phones) {
        smsDeliveryService.removeBlacklist(phones);
        return R.ok();
    }
}
