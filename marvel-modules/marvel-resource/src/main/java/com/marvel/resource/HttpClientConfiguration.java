package com.marvel.resource;

import com.marvel.system.api.ClientApi;
import com.marvel.system.api.DataScopeApi;
import com.marvel.system.api.DeptApi;
import com.marvel.system.api.DictApi;
import com.marvel.system.api.LogApi;
import com.marvel.system.api.PermissionApi;
import com.marvel.system.api.UserApi;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration(proxyBeanMethods = false)
@ImportHttpServices(group = "marvel-system", types = {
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
