package org.dromara.system.api;

import org.dromara.common.core.domain.R;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.Set;

/**
 * 用户权限处理
 *
 * @author Lion Li
 */
@HttpExchange
public interface PermissionApi {

    /**
     * 获取角色数据权限
     *
     * @param userId 用户id
     * @return 角色权限信息
     */
    @PostExchange("/user/rolePermissions")
    R<Set<String>> rolePermissions(@RequestBody Long userId);

    /**
     * 获取菜单数据权限
     *
     * @param userId 用户id
     * @return 菜单权限信息
     */
    @PostExchange("/user/menuPermissions")
    R<Set<String>> menuPermissions(@RequestBody Long userId);

}
