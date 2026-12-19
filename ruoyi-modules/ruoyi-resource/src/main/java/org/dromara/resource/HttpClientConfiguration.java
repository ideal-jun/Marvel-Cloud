package org.dromara.resource;

import org.dromara.system.api.ClientApi;
import org.dromara.system.api.DataScopeApi;
import org.dromara.system.api.DeptApi;
import org.dromara.system.api.DictApi;
import org.dromara.system.api.LogApi;
import org.dromara.system.api.PermissionApi;
import org.dromara.system.api.UserApi;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration(proxyBeanMethods = false)
@ImportHttpServices(group = "ruoyi-system", types = {
    ClientApi.class,
    DataScopeApi.class,
    DeptApi.class,
    DictApi.class,
    LogApi.class,
    PermissionApi.class,
    UserApi.class
})
class HttpClientConfiguration {
}
