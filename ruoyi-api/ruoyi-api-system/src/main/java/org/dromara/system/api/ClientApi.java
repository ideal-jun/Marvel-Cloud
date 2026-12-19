package org.dromara.system.api;

import org.dromara.common.core.domain.R;
import org.dromara.system.api.domain.vo.LoginClientVo;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

/**
 * 客户端服务
 *
 * @author Michelle.Chung
 */
@HttpExchange
public interface ClientApi {

    /**
     * 根据客户端id获取客户端详情
     *
     * @param clientId 客户端id
     * @return 客户端对象
     */
    @PostExchange("/client/byClientId")
    R<LoginClientVo> queryByClientId(@RequestBody String clientId);

}
