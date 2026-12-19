package org.dromara.resource.api;

import org.dromara.common.core.domain.R;
import org.dromara.resource.api.domain.SmsResult;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * 短信服务
 *
 * @author Feng
 */
@HttpExchange
public interface SmsApi {

    /**
     * 同步方法：发送固定消息模板短信
     *
     * @param phone   目标手机号
     * @param message 短信内容
     * @return 封装了短信发送结果的 SmsResult 对象
     */
    default SmsResult sendMessage(String phone, String message) {
        return sendMessage(new SendMessageByPhoneAndMessageRequest(phone, message)).checkedData();
    }

    record SendMessageByPhoneAndMessageRequest(String phone, String message) {
    }

    @PostExchange("/sms/sendMessageByPhoneAndMessage")
    R<SmsResult> sendMessage(@RequestBody SendMessageByPhoneAndMessageRequest request);

    /**
     * 同步方法：发送固定消息模板多模板参数短信
     *
     * @param phone    目标手机号
     * @param messages 短信模板参数，使用 LinkedHashMap 以保持参数顺序
     * @return 封装了短信发送结果的 SmsResult 对象
     */
    default SmsResult sendMessage(String phone, LinkedHashMap<String, String> messages) {
        return sendMessage(new SendMessageByPhoneAndMessagesRequest(phone, messages)).checkedData();
    }

    record SendMessageByPhoneAndMessagesRequest(String phone, LinkedHashMap<String, String> messages) {
    }

    @PostExchange("/sms/sendMessageByPhoneAndMessages")
    R<SmsResult> sendMessage(@RequestBody SendMessageByPhoneAndMessagesRequest request);

    /**
     * 同步方法：使用自定义模板发送短信
     *
     * @param phone      目标手机号
     * @param templateId 短信模板ID
     * @param messages   短信模板参数，使用 LinkedHashMap 以保持参数顺序
     * @return 封装了短信发送结果的 SmsResult 对象
     */
    default SmsResult sendMessage(String phone, String templateId, LinkedHashMap<String, String> messages) {
        return sendMessage(new SendMessageByPhoneAndTemplateIdAndMessagesRequest(phone, templateId, messages)).checkedData();
    }

    record SendMessageByPhoneAndTemplateIdAndMessagesRequest(String phone, String templateId, LinkedHashMap<String, String> messages) {
    }

    @PostExchange("/sms/sendMessageByPhoneAndTemplateIdAndMessages")
    R<SmsResult> sendMessage(@RequestBody SendMessageByPhoneAndTemplateIdAndMessagesRequest request);

    /**
     * 同步方法：群发固定模板短信
     *
     * @param phones  目标手机号列表（1~1000）
     * @param message 短信内容
     * @return 封装了短信发送结果的 SmsResult 对象
     */
    default SmsResult messageTexting(List<String> phones, String message) {
        return messageTexting(new MessageTextingByPhonesAndMessageRequest(phones, message)).checkedData();
    }

    record MessageTextingByPhonesAndMessageRequest(List<String> phones, String message) {
    }

    @PostExchange("/sms/messageTextingByPhonesAndMessage")
    R<SmsResult> messageTexting(@RequestBody MessageTextingByPhonesAndMessageRequest request);

    /**
     * 同步方法：使用自定义模板群发短信
     *
     * @param phones     目标手机号列表（1~1000）（1~1000）
     * @param templateId 短信模板ID
     * @param messages   短信模板参数，使用 LinkedHashMap 以保持参数顺序
     * @return 封装了短信发送结果的 SmsResult 对象
     */
    default SmsResult messageTexting(List<String> phones, String templateId, LinkedHashMap<String, String> messages) {
        return messageTexting(new MessageTextingByPhonesAndTemplateIdAndMessagesRequest(phones, templateId, messages)).checkedData();
    }

    record MessageTextingByPhonesAndTemplateIdAndMessagesRequest(List<String> phones, String templateId, LinkedHashMap<String, String> messages) {
    }

    @PostExchange("/sms/messageTextingByPhonesAndTemplateIdAndMessages")
    R<SmsResult> messageTexting(@RequestBody MessageTextingByPhonesAndTemplateIdAndMessagesRequest request);

    /**
     * 异步方法：发送固定消息模板短信
     *
     * @param phone   目标手机号
     * @param message 短信内容
     */
    default void sendMessageAsync(String phone, String message) {
        sendMessageAsync(new SendMessageAsyncByPhoneAndMessageRequest(phone, message)).checkedData();
    }

    record SendMessageAsyncByPhoneAndMessageRequest(String phone, String message) {
    }

    @PostExchange("/sms/sendMessageAsyncByPhoneAndMessage")
    R<Void> sendMessageAsync(@RequestBody SendMessageAsyncByPhoneAndMessageRequest request);

    /**
     * 异步方法：使用自定义模板发送短信
     *
     * @param phone      目标手机号
     * @param templateId 短信模板ID
     * @param messages   短信模板参数，使用 LinkedHashMap 以保持参数顺序
     */
    default void sendMessageAsync(String phone, String templateId, LinkedHashMap<String, String> messages) {
        sendMessageAsync(new SendMessageAsyncByPhoneAndTemplateIdAndMessagesRequest(phone, templateId, messages)).checkedData();
    }

    record SendMessageAsyncByPhoneAndTemplateIdAndMessagesRequest(String phone, String templateId, LinkedHashMap<String, String> messages) {
    }

    @PostExchange("/sms/sendMessageAsyncByPhoneAndTemplateIdAndMessages")
    R<Void> sendMessageAsync(@RequestBody SendMessageAsyncByPhoneAndTemplateIdAndMessagesRequest request);

    /**
     * 延迟发送：发送固定消息模板短信
     *
     * @param phone       目标手机号
     * @param message     短信内容
     * @param delayedTime 延迟发送时间（毫秒）
     */
    default void delayMessage(String phone, String message, Long delayedTime) {
        delayMessage(new DelayMessageByPhoneAndMessageAndDelayedTimeRequest(phone, message, delayedTime)).checkedData();
    }

    record DelayMessageByPhoneAndMessageAndDelayedTimeRequest(String phone, String message, Long delayedTime) {
    }

    @PostExchange("/sms/delayMessageByPhoneAndMessageAndDelayedTime")
    R<Void> delayMessage(@RequestBody DelayMessageByPhoneAndMessageAndDelayedTimeRequest request);

    /**
     * 延迟发送：使用自定义模板发送定时短信
     *
     * @param phone       目标手机号
     * @param templateId  短信模板ID
     * @param messages    短信模板参数，使用 LinkedHashMap 以保持参数顺序
     * @param delayedTime 延迟发送时间（毫秒）
     */
    default void delayMessage(String phone, String templateId, LinkedHashMap<String, String> messages, Long delayedTime) {
        delayMessage(new DelayMessageByPhoneAndTemplateIdAndMessagesAndDelayedTimeRequest(phone, templateId, messages, delayedTime)).checkedData();
    }

    record DelayMessageByPhoneAndTemplateIdAndMessagesAndDelayedTimeRequest(String phone, String templateId, LinkedHashMap<String, String> messages, Long delayedTime) {
    }

    @PostExchange("/sms/delayMessageByPhoneAndTemplateIdAndMessagesAndDelayedTime")
    R<Void> delayMessage(@RequestBody DelayMessageByPhoneAndTemplateIdAndMessagesAndDelayedTimeRequest request);

    /**
     * 延迟群发：群发延迟短信
     *
     * @param phones      目标手机号列表（1~1000）
     * @param message     短信内容
     * @param delayedTime 延迟发送时间（毫秒）
     */
    default void delayMessageTexting(List<String> phones, String message, Long delayedTime) {
        delayMessageTexting(new DelayMessageTextingByPhonesAndMessageAndDelayedTimeRequest(phones, message, delayedTime)).checkedData();
    }

    record DelayMessageTextingByPhonesAndMessageAndDelayedTimeRequest(List<String> phones, String message, Long delayedTime) {
    }

    @PostExchange("/sms/delayMessageTextingByPhonesAndMessageAndDelayedTime")
    R<Void> delayMessageTexting(@RequestBody DelayMessageTextingByPhonesAndMessageAndDelayedTimeRequest request);

    /**
     * 延迟群发：使用自定义模板发送群体延迟短信
     *
     * @param phones      目标手机号列表（1~1000）
     * @param templateId  短信模板ID
     * @param messages    短信模板参数，使用 LinkedHashMap 以保持参数顺序
     * @param delayedTime 延迟发送时间（毫秒）
     */
    default void delayMessageTexting(List<String> phones, String templateId, LinkedHashMap<String, String> messages, Long delayedTime) {
        delayMessageTexting(new DelayMessageTextingByPhonesAndTemplateIdAndMessagesAndDelayedTimeRequest(phones, templateId, messages, delayedTime)).checkedData();
    }

    record DelayMessageTextingByPhonesAndTemplateIdAndMessagesAndDelayedTimeRequest(List<String> phones, String templateId, LinkedHashMap<String, String> messages, Long delayedTime) {
    }

    @PostExchange("/sms/delayMessageTextingByPhonesAndTemplateIdAndMessagesAndDelayedTime")
    R<Void> delayMessageTexting(@RequestBody DelayMessageTextingByPhonesAndTemplateIdAndMessagesAndDelayedTimeRequest request);

    /**
     * 加入黑名单
     *
     * @param phone 手机号
     */
    @PostExchange("/sms/addBlacklistByPhone")
    R<Void> addBlacklist(@RequestBody String phone);

    /**
     * 加入黑名单
     *
     * @param phones 手机号列表
     */
    @PostExchange("/sms/addBlacklistByPhones")
    R<Void> addBlacklist(@RequestBody List<String> phones);

    /**
     * 移除黑名单
     *
     * @param phone 手机号
     */
    @PostExchange("/sms/removeBlacklistByPhone")
    R<Void> removeBlacklist(@RequestBody String phone);

    /**
     * 移除黑名单
     *
     * @param phones 手机号
     */
    @PostExchange("/sms/removeBlacklistByPhones")
    R<Void> removeBlacklist(@RequestBody List<String> phones);

}
