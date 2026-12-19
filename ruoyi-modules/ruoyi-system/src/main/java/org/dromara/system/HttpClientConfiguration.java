package org.dromara.system;

import org.dromara.common.core.domain.R;
import org.dromara.resource.api.FileApi;
import org.dromara.resource.api.MessageApi;
import org.dromara.system.api.ClientApi;
import org.dromara.system.domain.convert.SysClientVoConvert;
import org.dromara.system.service.ISysClientService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration(proxyBeanMethods = false)
@ImportHttpServices(group = "ruoyi-resource", types = {
    FileApi.class,
    MessageApi.class
})
class HttpClientConfiguration {

    /** 系统自身的审计日志直接查询本地服务，避免 HTTP 回调。 */
    @Bean
    ClientApi localClientLookup(ISysClientService clients, SysClientVoConvert converter) {
        return id -> R.data(converter.convert(clients.queryByClientId(id)));
    }
}
