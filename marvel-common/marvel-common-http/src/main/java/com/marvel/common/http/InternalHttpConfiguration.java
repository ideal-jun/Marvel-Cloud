package com.marvel.common.http;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.same.SaSameUtil;
import lombok.extern.slf4j.Slf4j;
import com.marvel.common.core.exception.ServiceException;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.support.RestClientHttpServiceGroupConfigurer;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
@AutoConfiguration
public class InternalHttpConfiguration {

    @Bean
    RestClientHttpServiceGroupConfigurer internalClients() {
        return groups -> groups.filterByName("marvel-system", "marvel-resource", "marvel-workflow")
            .forEachClient((group, builder) -> builder.requestInterceptor(interceptor()));
    }

    private ClientHttpRequestInterceptor interceptor() {
        return (request, body, execution) -> {
            var headers = request.getHeaders();
            if (SaManager.getConfig().getCheckSameToken()) {
                headers.set(SaSameUtil.SAME_TOKEN, SaSameUtil.getToken());
            }
            // 只转发会话凭据，由目标服务从共享会话恢复用户及权限。后台任务不伪造登录态。
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
                String name = SaManager.getConfig().getTokenName();
                String token = attrs.getRequest().getHeader(name);
                if (token != null) {
                    headers.set(name, token);
                }
            }
            long start = System.nanoTime();
            String path = request.getURI().getPath();
            try {
                var response = execution.execute(request, body);
                if (response.getStatusCode().isError()) {
                    try (response) {
                        int status = response.getStatusCode().value();
                        log.warn("内部调用失败 {} HTTP {}", path, status);
                        throw new ServiceException("内部服务调用失败", status);
                    }
                }
                return response;
            } catch (IOException e) {
                log.warn("内部服务不可用 {} {}", path, e.getClass().getSimpleName());
                throw new ServiceException("内部服务不可用", 503);
            } finally {
                log.debug("内部调用 {} {}ms", path, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start));
            }
        };
    }
}
