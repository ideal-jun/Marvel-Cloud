package org.dromara.system.api;

import org.dromara.common.core.domain.R;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

/**
 * 数据权限服务
 *
 * @author Lion Li
 */
@HttpExchange
public interface DataScopeApi {

    /**
     * 获取角色自定义权限语句
     *
     * @param roleId 角色ID
     * @return 返回角色的自定义权限语句，如果没有找到则返回 null
     */
    @PostExchange("/role/scope")
    R<String> getRoleCustom(@RequestBody Long roleId);

    /**
     * 获取部门和下级权限语句
     *
     * @param deptId 部门ID
     * @return 返回部门及其下级的权限语句，如果没有找到则返回 null
     */
    @PostExchange("/dept/scope")
    R<String> getDeptAndChild(@RequestBody Long deptId);

}
