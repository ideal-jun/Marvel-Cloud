package org.dromara.workflow;

import org.dromara.resource.api.FileApi;
import org.dromara.resource.api.MailApi;
import org.dromara.resource.api.MessageApi;
import org.dromara.resource.api.SmsApi;
import org.dromara.system.api.ClientApi;
import org.dromara.system.api.DataScopeApi;
import org.dromara.system.api.DeptApi;
import org.dromara.system.api.DictApi;
import org.dromara.system.api.LogApi;
import org.dromara.system.api.PermissionApi;
import org.dromara.system.api.PostApi;
import org.dromara.system.api.RoleApi;
import org.dromara.system.api.TaskAssigneeApi;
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
    PostApi.class,
    RoleApi.class,
    TaskAssigneeApi.class,
    UserApi.class
})
@ImportHttpServices(group = "ruoyi-resource", types = {
    FileApi.class,
    MailApi.class,
    MessageApi.class,
    SmsApi.class
})
class HttpClientConfiguration {
}
