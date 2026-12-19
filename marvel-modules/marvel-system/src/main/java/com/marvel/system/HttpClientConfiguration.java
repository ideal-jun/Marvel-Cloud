package com.marvel.system;

import com.marvel.common.core.domain.R;
import com.marvel.resource.api.FileApi;
import com.marvel.resource.api.MessageApi;
import com.marvel.system.api.ClientApi;
import com.marvel.system.domain.convert.SysClientVoConvert;
import com.marvel.system.service.ISysClientService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration(proxyBeanMethods = false)
@ImportHttpServices(group = "marvel-resource", types = {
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
