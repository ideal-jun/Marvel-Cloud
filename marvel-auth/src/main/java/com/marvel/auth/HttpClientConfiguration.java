package com.marvel.auth;

import com.marvel.resource.api.MessageApi;
import com.marvel.system.api.ClientApi;
import com.marvel.system.api.ConfigApi;
import com.marvel.system.api.DictApi;
import com.marvel.system.api.LogApi;
import com.marvel.system.api.PermissionApi;
import com.marvel.system.api.UserApi;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration(proxyBeanMethods = false)
@ImportHttpServices(group = "marvel-system", types = {
    ClientApi.class,
    ConfigApi.class,
    DictApi.class,
    LogApi.class,
    PermissionApi.class,
    UserApi.class
})
@ImportHttpServices(group = "marvel-resource", types = {
    MessageApi.class
})
class HttpClientConfiguration {
}
