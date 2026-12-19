package com.marvel.common.http;

import com.marvel.common.core.domain.R;
import com.marvel.common.core.exception.ServiceException;
import com.marvel.resource.api.FileApi;
import com.marvel.resource.api.MailApi;
import com.marvel.resource.api.MessageApi;
import com.marvel.resource.api.SmsApi;
import com.marvel.system.api.ClientApi;
import com.marvel.system.api.ConfigApi;
import com.marvel.system.api.DataScopeApi;
import com.marvel.system.api.DeptApi;
import com.marvel.system.api.DictApi;
import com.marvel.system.api.LogApi;
import com.marvel.system.api.PermissionApi;
import com.marvel.system.api.PostApi;
import com.marvel.system.api.RoleApi;
import com.marvel.system.api.TaskAssigneeApi;
import com.marvel.system.api.UserApi;
import com.marvel.system.api.domain.bo.PasswordLoginRequest;
import com.marvel.workflow.api.WorkflowApi;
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
