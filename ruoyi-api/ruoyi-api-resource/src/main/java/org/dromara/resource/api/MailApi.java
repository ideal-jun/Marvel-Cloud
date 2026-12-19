package org.dromara.resource.api;

import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

/**
 * 邮件服务
 *
 * @author Lion Li
 */
@HttpExchange
public interface MailApi {

    /**
     * 发送邮件
     *
     * @param to      接收人
     * @param subject 标题
     * @param text    内容
     */
    default void send(String to, String subject, String text) throws ServiceException {
        send(new SendRequest(to, subject, text)).checkedData();
    }

    record SendRequest(String to, String subject, String text) {
    }

    @PostExchange("/mail/send")
    R<Void> send(@RequestBody SendRequest request) throws ServiceException;

}
