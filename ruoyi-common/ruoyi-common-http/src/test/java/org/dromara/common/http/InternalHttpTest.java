package org.dromara.common.http;

import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.resource.api.FileApi;
import org.dromara.resource.api.MailApi;
import org.dromara.resource.api.MessageApi;
import org.dromara.resource.api.SmsApi;
import org.dromara.system.api.ClientApi;
import org.dromara.system.api.ConfigApi;
import org.dromara.system.api.DataScopeApi;
import org.dromara.system.api.DeptApi;
import org.dromara.system.api.DictApi;
import org.dromara.system.api.LogApi;
import org.dromara.system.api.PermissionApi;
import org.dromara.system.api.PostApi;
import org.dromara.system.api.RoleApi;
import org.dromara.system.api.TaskAssigneeApi;
import org.dromara.system.api.UserApi;
import org.dromara.system.api.domain.bo.PasswordLoginRequest;
import org.dromara.workflow.api.WorkflowApi;
import org.junit.jupiter.api.Test;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class InternalHttpTest {

    @Test
    void everyRemoteMethodHasUniqueMappingOrLocalDefault() {
        var factory = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(RestClient.create())).build();
        var paths = new HashSet<String>();
        for (var api : List.of(UserApi.class, ClientApi.class, ConfigApi.class,
            DataScopeApi.class, DeptApi.class, DictApi.class, LogApi.class,
            PermissionApi.class, PostApi.class, RoleApi.class, TaskAssigneeApi.class,
            FileApi.class, MailApi.class, MessageApi.class, SmsApi.class,
            WorkflowApi.class)) {
            assertNotNull(factory.createClient(api));
            assertNotNull(api.getAnnotation(HttpExchange.class));
            for (var method : api.getDeclaredMethods()) {
                if (method.isDefault() || method.isSynthetic()) {
                    continue;
                }
                var exchange = AnnotatedElementUtils.findMergedAnnotation(method, HttpExchange.class);
                assertNotNull(exchange, method.toString());
                assertEquals(R.class, method.getReturnType(), method.toString());
                assertTrue(exchange.url().startsWith("/"));
                String route = exchange.method() + " " + exchange.url();
                assertTrue(paths.add(route), route);
                for (var parameter : method.getParameters()) {
                    assertTrue(parameter.isAnnotationPresent(RequestBody.class)
                        || parameter.isAnnotationPresent(PathVariable.class), route);
                }
            }
        }
    }

    @Test
    void loginAndMessageCallsUseTypedRequests() {
        var builder = RestClient.builder().baseUrl("http://test");
        var server = MockRestServiceServer.bindTo(builder).build();
        var factory = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(builder.build())).build();
        server.expect(requestTo("http://test/user/loginByUsername"))
            .andExpect(content().json("{\"username\":\"tester\",\"password\":\"example\"}"))
            .andRespond(withSuccess("{\"code\":200,\"data\":{\"userId\":\"9007199254740993\"}}", MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://test/message/publishMessagePayload"))
            .andExpect(content().json("{\"userIds\":[42],\"payload\":{\"message\":\"ok\"}}"))
            .andRespond(withSuccess("{\"code\":200}", MediaType.APPLICATION_JSON));
        var user = factory.createClient(UserApi.class).authenticate(new PasswordLoginRequest("tester", "example")).checkedData();
        assertEquals(9007199254740993L, user.getUserId());
        factory.createClient(MessageApi.class).publishMessage(List.of(42L), "ok");
        server.verify();
    }

    @Test
    void checkBusinessStatusBeforeUsingData() {
        var error = assertThrows(ServiceException.class, () -> R.fail(409, "disabled").checkedData());
        assertEquals(409, error.getCode());
        assertEquals("disabled", error.getMessage());
        assertNull(R.ok().checkedData());
    }

}
