package org.dromara.system.api.domain.bo;

/** 仅在认证服务和系统服务之间传递登录所需的凭据。 */
public record PasswordLoginRequest(String username, String password) {
    @Override
    public String toString() {
        return "PasswordLoginRequest[redacted]";
    }
}
