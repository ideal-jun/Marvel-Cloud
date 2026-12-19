package org.dromara.common.core.service.impl;

import org.dromara.common.core.service.PermissionService;
import org.dromara.system.api.PermissionApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * 权限服务
 *
 * @author Lion Li
 */
@Service
public class PermissionServiceImpl implements PermissionService {

    @Autowired
    private PermissionApi permissionApi;

    @Override
    public Set<String> getRolePermission(Long userId) {
        return permissionApi.rolePermissions(userId).checkedData();
    }

    @Override
    public Set<String> getMenuPermission(Long userId) {
        return permissionApi.menuPermissions(userId).checkedData();
    }

}
