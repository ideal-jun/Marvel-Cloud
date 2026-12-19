package com.marvel.workflow;

import com.marvel.resource.api.FileApi;
import com.marvel.resource.api.MailApi;
import com.marvel.resource.api.MessageApi;
import com.marvel.resource.api.SmsApi;
import com.marvel.system.api.ClientApi;
import com.marvel.system.api.DataScopeApi;
import com.marvel.system.api.DeptApi;
import com.marvel.system.api.DictApi;
import com.marvel.system.api.LogApi;
import com.marvel.system.api.PermissionApi;
import com.marvel.system.api.PostApi;
import com.marvel.system.api.RoleApi;
import com.marvel.system.api.TaskAssigneeApi;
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
    PostApi.class,
    RoleApi.class,
    TaskAssigneeApi.class,
    UserApi.class
})
@ImportHttpServices(group = "marvel-resource", types = {
    FileApi.class,
    MailApi.class,
    MessageApi.class,
    SmsApi.class
})
class HttpClientConfiguration {
}
