package org.dromara.resource.service;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.mail.core.MailBuilder;
import org.dromara.resource.api.MailApi.SendRequest;
import org.springframework.stereotype.Service;

/**
 * 邮件服务
 *
 * @author Lion Li
 */
@RequiredArgsConstructor
@Service
public class MailDeliveryService {

    /**
     * 发送邮件
     *
     * @param request 请求参数
     */
    public void send(SendRequest request) throws ServiceException {
        String to = request.to();
        String subject = request.subject();
        String text = request.text();
        MailBuilder.of().to(to).subject(subject).text(text).send();
    }

}
