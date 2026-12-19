package org.dromara.auth;

import org.dromara.resource.api.MessageApi;
import org.dromara.system.api.ClientApi;
import org.dromara.system.api.ConfigApi;
import org.dromara.system.api.DictApi;
import org.dromara.system.api.LogApi;
import org.dromara.system.api.PermissionApi;
import org.dromara.system.api.UserApi;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration(proxyBeanMethods = false)
@ImportHttpServices(group = "ruoyi-system", types = {
    ClientApi.class,
    ConfigApi.class,
    DictApi.class,
    LogApi.class,
    PermissionApi.class,
    UserApi.class
})
@ImportHttpServices(group = "ruoyi-resource", types = {
    MessageApi.class
})
class HttpClientConfiguration {
}
