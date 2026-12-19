package org.dromara.system.api.domain.bo;


import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/** 已完成密码散列的账号注册请求，不接收角色、状态或数据范围。 */
@Data
public class RegisterUserRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String userName;
    private String nickName;
    private String userType;
    private String password;
}
