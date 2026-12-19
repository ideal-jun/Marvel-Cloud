package org.dromara.resource.service;

import lombok.RequiredArgsConstructor;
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
import org.dromara.resource.api.domain.SmsResult;
import org.dromara.sms4j.api.SmsBlend;
import org.dromara.sms4j.api.entity.SmsResponse;
import org.dromara.sms4j.core.factory.SmsFactory;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * 短信服务
 *
 * @author Feng
 */
@RequiredArgsConstructor
@Service
public class SmsDeliveryService {

    /**
     * 获取特定供应商类型的 SmsBlend 实例
     *
     * @return SmsBlend 实例，代表指定供应商类型
     */
    private SmsBlend getSmsBlend() {
        // 自动获取一个短信服务商
        // return SmsFactory.getSmsBlend();
        // 可自定义厂商配置获取规则 例如根据租户获取 或 负载均衡多个厂商等
        return SmsFactory.getSmsBlend("config1");
    }

    /**
     * 根据给定的 SmsResponse 对象创建并返回一个 SmsResult 对象，封装短信发送的响应信息
     *
     * @param smsResponse 短信发送的响应信息
     * @return 封装了短信发送结果的 SmsResult 对象
     */
    private SmsResult getRemoteSms(SmsResponse smsResponse) {
        // 创建一个 SmsResult 对象，封装响应信息
        SmsResult sms = new SmsResult();
        sms.setSuccess(smsResponse.isSuccess());
        sms.setResponse(smsResponse.getData().toString());
        sms.setConfigId(smsResponse.getConfigId());
        return sms;
    }

    /**
     * 同步方法：发送简单文本短信
     *
     * @param request 请求参数
     * @return 封装了短信发送结果的 SmsResult 对象
     */
    public SmsResult sendMessage(SendMessageByPhoneAndMessageRequest request) {
        String phone = request.phone();
        String message = request.message();
        // 调用 getSmsBlend 方法获取对应短信供应商的 SmsBlend 实例
        SmsResponse smsResponse = getSmsBlend().sendMessage(phone, message);
        return getRemoteSms(smsResponse);
    }

    /**
     * 同步方法：发送固定消息模板多模板参数短信
     *
     * @param request 请求参数
     * @return 封装了短信发送结果的 SmsResult 对象
     */
    public SmsResult sendMessage(SendMessageByPhoneAndMessagesRequest request) {
        String phone = request.phone();
        LinkedHashMap<String, String> messages = request.messages();
        SmsResponse smsResponse = getSmsBlend().sendMessage(phone, messages);
        return getRemoteSms(smsResponse);
    }

    /**
     * 同步方法：发送带参数的短信
     *
     * @param request 请求参数
     * @return 封装了短信发送结果的 SmsResult 对象
     */
    public SmsResult sendMessage(SendMessageByPhoneAndTemplateIdAndMessagesRequest request) {
        String phone = request.phone();
        String templateId = request.templateId();
        LinkedHashMap<String, String> messages = request.messages();
        // 调用 getSmsBlend 方法获取对应短信供应商的 SmsBlend 实例
        SmsResponse smsResponse = getSmsBlend().sendMessage(phone, templateId, messages);
        return getRemoteSms(smsResponse);
    }

    /**
     * 同步方法：群发简单文本短信
     *
     * @param request 请求参数
     * @return 封装了短信发送结果的 SmsResult 对象
     */
    public SmsResult messageTexting(MessageTextingByPhonesAndMessageRequest request) {
        List<String> phones = request.phones();
        String message = request.message();
        // 调用 getSmsBlend 方法获取对应短信供应商的 SmsBlend 实例
        SmsResponse smsResponse = getSmsBlend().massTexting(phones, message);
        return getRemoteSms(smsResponse);
    }

    /**
     * 同步方法：群发带参数的短信
     *
     * @param request 请求参数
     * @return 封装了短信发送结果的 SmsResult 对象
     */
    public SmsResult messageTexting(MessageTextingByPhonesAndTemplateIdAndMessagesRequest request) {
        List<String> phones = request.phones();
        String templateId = request.templateId();
        LinkedHashMap<String, String> messages = request.messages();
        // 调用 getSmsBlend 方法获取对应短信供应商的 SmsBlend 实例
        SmsResponse smsResponse = getSmsBlend().massTexting(phones, templateId, messages);
        return getRemoteSms(smsResponse);
    }

    /**
     * 异步方法：发送简单文本短信
     *
     * @param request 请求参数
     */
    public void sendMessageAsync(SendMessageAsyncByPhoneAndMessageRequest request) {
        String phone = request.phone();
        String message = request.message();
        getSmsBlend().sendMessageAsync(phone, message);
    }

    /**
     * 异步方法：发送带参数的短信
     *
     * @param request 请求参数
     */
    public void sendMessageAsync(SendMessageAsyncByPhoneAndTemplateIdAndMessagesRequest request) {
        String phone = request.phone();
        String templateId = request.templateId();
        LinkedHashMap<String, String> messages = request.messages();
        getSmsBlend().sendMessageAsync(phone, templateId, messages);
    }

    /**
     * 延迟发送简单文本短信
     *
     * @param request 请求参数
     */
    public void delayMessage(DelayMessageByPhoneAndMessageAndDelayedTimeRequest request) {
        String phone = request.phone();
        String message = request.message();
        Long delayedTime = request.delayedTime();
        getSmsBlend().delayedMessage(phone, message, delayedTime);
    }

    /**
     * 延迟发送带参数的短信
     *
     * @param request 请求参数
     */
    public void delayMessage(DelayMessageByPhoneAndTemplateIdAndMessagesAndDelayedTimeRequest request) {
        String phone = request.phone();
        String templateId = request.templateId();
        LinkedHashMap<String, String> messages = request.messages();
        Long delayedTime = request.delayedTime();
        getSmsBlend().delayedMessage(phone, templateId, messages, delayedTime);
    }

    /**
     * 延迟群发简单文本短信
     *
     * @param request 请求参数
     */
    public void delayMessageTexting(DelayMessageTextingByPhonesAndMessageAndDelayedTimeRequest request) {
        List<String> phones = request.phones();
        String message = request.message();
        Long delayedTime = request.delayedTime();
        getSmsBlend().delayMassTexting(phones, message, delayedTime);
    }

    /**
     * 延迟批量发送带参数的短信
     *
     * @param request 请求参数
     */
    public void delayMessageTexting(DelayMessageTextingByPhonesAndTemplateIdAndMessagesAndDelayedTimeRequest request) {
        List<String> phones = request.phones();
        String templateId = request.templateId();
        LinkedHashMap<String, String> messages = request.messages();
        Long delayedTime = request.delayedTime();
        getSmsBlend().delayMassTexting(phones, templateId, messages, delayedTime);
    }

    /**
     * 加入黑名单
     *
     * @param phone 手机号
     */
    public void addBlacklist(String phone) {
        getSmsBlend().joinInBlacklist(phone);
    }

    /**
     * 加入黑名单
     *
     * @param phones 手机号列表
     */
    public void addBlacklist(List<String> phones) {
        getSmsBlend().batchJoinBlacklist(phones);
    }

    /**
     * 移除黑名单
     *
     * @param phone 手机号
     */
    public void removeBlacklist(String phone) {
        getSmsBlend().removeFromBlacklist(phone);
    }

    /**
     * 移除黑名单
     *
     * @param phones 手机号
     */
    public void removeBlacklist(List<String> phones) {
        getSmsBlend().batchRemovalFromBlacklist(phones);
    }

}
