package org.dromara.resource.api;

import org.dromara.common.core.domain.R;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.Map;

/**
 * 文件服务
 *
 * @author Lion Li
 */
@HttpExchange
public interface FileApi {

    /** 按文件 ID 批量获取访问地址。 */
    @PostExchange("/oss/urls")
    R<Map<Long, String>> selectByIds(@RequestBody String ossIds);
}
