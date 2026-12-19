package com.marvel.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.convert.Convert;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import com.marvel.common.core.constant.SystemConstants;
import com.marvel.common.core.domain.R;
import com.marvel.common.core.utils.StringUtils;
import com.marvel.common.log.annotation.Log;
import com.marvel.common.log.enums.BusinessType;
import com.marvel.common.redis.annotation.RepeatSubmit;
import com.marvel.common.web.core.BaseController;
import com.marvel.system.api.domain.bo.TaskAssigneeQuery;
import com.marvel.system.api.domain.vo.DeptSummaryVo;
import com.marvel.system.api.domain.vo.TaskAssigneeVo;
import com.marvel.system.domain.bo.SysDeptBo;
import com.marvel.system.domain.vo.SysDeptVo;
import com.marvel.system.service.DepartmentLookupService;
import com.marvel.system.service.DepartmentScopeService;
import com.marvel.system.service.ISysDeptService;
import com.marvel.system.service.ISysPostService;
import com.marvel.system.service.TaskAssigneeService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 部门信息
 *
 * @author Lion Li
 */
@Validated
@RequiredArgsConstructor
@RestController
public class SysDeptController extends BaseController {

    private final ISysDeptService deptService;
    private final ISysPostService postService;
    private final DepartmentLookupService departmentLookupService;
    private final DepartmentScopeService departmentScopeService;
    private final TaskAssigneeService taskAssigneeService;

    /**
     * 获取部门列表
     */
    @SaCheckPermission("system:dept:list")
    @GetMapping("/dept/list")
    public R<List<SysDeptVo>> list(SysDeptBo dept) {
        List<SysDeptVo> depts = deptService.selectDeptList(dept);
        return R.ok(depts);
    }

    /**
     * 查询部门列表（排除节点）
     *
     * @param deptId 部门ID
     */
    @SaCheckPermission("system:dept:list")
    @GetMapping("/dept/list/exclude/{deptId}")
    public R<List<SysDeptVo>> excludeChild(@PathVariable(value = "deptId") Long deptId) {
        List<SysDeptVo> depts = deptService.selectDeptList(new SysDeptBo());
        depts.removeIf(d -> d.getDeptId().equals(deptId)
            || StringUtils.splitList(d.getAncestors()).contains(Convert.toStr(deptId)));
        return R.ok(depts);
    }

    /**
     * 根据部门编号获取详细信息
     *
     * @param deptId 部门ID
     */
    @SaCheckPermission("system:dept:query")
    @GetMapping(value = "/dept/{deptId}")
    public R<SysDeptVo> getInfo(@PathVariable Long deptId) {
        deptService.checkDeptDataScope(deptId);
        return R.ok(deptService.selectDeptById(deptId));
    }

    /**
     * 新增部门
     */
    @SaCheckPermission("system:dept:add")
    @Log(title = "部门管理", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/dept")
    public R<Void> add(@Validated @RequestBody SysDeptBo dept) {
        if (!deptService.checkDeptNameUnique(dept)) {
            return R.fail("新增部门'" + dept.getDeptName() + "'失败，部门名称已存在");
        }
        return toAjax(deptService.insertDept(dept));
    }

    /**
     * 修改部门
     */
    @SaCheckPermission("system:dept:edit")
    @Log(title = "部门管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/dept")
    public R<Void> edit(@Validated @RequestBody SysDeptBo dept) {
        Long deptId = dept.getDeptId();
        deptService.checkDeptDataScope(deptId);
        if (!deptService.checkDeptNameUnique(dept)) {
            return R.fail("修改部门'" + dept.getDeptName() + "'失败，部门名称已存在");
        } else if (dept.getParentId().equals(deptId)) {
            return R.fail("修改部门'" + dept.getDeptName() + "'失败，上级部门不能是自己");
        } else if (StringUtils.equals(SystemConstants.DISABLE, dept.getStatus())) {
            if (deptService.selectNormalChildrenDeptById(deptId) > 0) {
                return R.fail("该部门包含未停用的子部门!");
            } else if (deptService.checkDeptExistUser(deptId)) {
                return R.fail("该部门下存在已分配用户，不能禁用!");
            }
        }
        return toAjax(deptService.updateDept(dept));
    }

    /**
     * 删除部门
     *
     * @param deptId 部门ID
     */
    @SaCheckPermission("system:dept:remove")
    @Log(title = "部门管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/dept/{deptId}")
    public R<Void> remove(@PathVariable Long deptId) {
        if (StringUtils.equals(SystemConstants.ROOT_DEPT_ANCESTORS, String.valueOf(deptId))) {
            return R.warn("根部门不允许删除");
        }
        if (deptService.hasChildByDeptId(deptId)) {
            return R.warn("存在下级部门,不允许删除");
        }
        if (deptService.checkDeptExistUser(deptId)) {
            return R.warn("部门存在用户,不允许删除");
        }
        if (postService.countPostByDeptId(deptId) > 0) {
            return R.warn("部门存在岗位,不允许删除");
        }
        deptService.checkDeptDataScope(deptId);
        return toAjax(deptService.deleteDeptById(deptId));
    }

    /**
     * 获取部门选择框列表
     *
     * @param deptIds 部门ID串
     */
    @SaCheckPermission("system:dept:query")
    @GetMapping("/dept/optionselect")
    public R<List<SysDeptVo>> optionselect(@RequestParam(required = false) Long[] deptIds) {
        return R.ok(deptService.selectDeptByIds(deptIds == null ? null : List.of(deptIds)));
    }

    @Hidden
    @PostMapping("/dept/selectDeptNameByIds")
    public R<String> selectDeptNameByIds(@RequestBody String deptIds) {
        return departmentLookupService.selectDeptNameByIds(deptIds);
    }

    @Hidden
    @PostMapping("/dept/selectDeptLeaderById")
    public R<Long> selectDeptLeaderById(@RequestBody Long deptId) {
        return departmentLookupService.selectDeptLeaderById(deptId);
    }

    @Hidden
    @PostMapping("/dept/selectDeptsByList")
    public R<List<DeptSummaryVo>> selectDeptsByList() {
        return departmentLookupService.selectDeptsByList();
    }

    @Hidden
    @PostMapping("/dept/selectDeptNamesByIds")
    public R<Map<Long, String>> selectDeptNamesByIds(@RequestBody Collection<Long> deptIds) {
        return departmentLookupService.selectDeptNamesByIds(deptIds);
    }

    @Hidden
    @PostMapping("/dept/assignees")
    public R<TaskAssigneeVo> selectDeptsByTaskAssigneeList(@RequestBody TaskAssigneeQuery taskQuery) {
        return R.data(taskAssigneeService.selectDeptsByTaskAssigneeList(taskQuery));
    }

    @Hidden
    @PostMapping("/dept/scope")
    public R<String> getDeptAndChild(@RequestBody Long deptId) {
        return departmentScopeService.getDeptAndChild(deptId);
    }
}
