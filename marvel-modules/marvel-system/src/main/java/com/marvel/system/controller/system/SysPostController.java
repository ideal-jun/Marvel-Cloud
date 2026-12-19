package com.marvel.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.util.ObjectUtil;
import jakarta.servlet.http.HttpServletResponse;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import com.marvel.common.core.constant.SystemConstants;
import com.marvel.common.core.domain.PageResult;
import com.marvel.common.core.domain.R;
import com.marvel.common.excel.utils.ExcelBuilder;
import com.marvel.common.log.annotation.Log;
import com.marvel.common.log.enums.BusinessType;
import com.marvel.common.mybatis.core.page.PageQuery;
import com.marvel.common.redis.annotation.RepeatSubmit;
import com.marvel.common.web.core.BaseController;
import com.marvel.system.api.domain.bo.TaskAssigneeQuery;
import com.marvel.system.api.domain.vo.TaskAssigneeVo;
import com.marvel.system.domain.bo.SysDeptBo;
import com.marvel.system.domain.bo.SysPostBo;
import com.marvel.system.domain.vo.SysPostVo;
import com.marvel.system.service.ISysDeptService;
import com.marvel.system.service.ISysPostService;
import com.marvel.system.service.TaskAssigneeService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 岗位信息操作处理
 *
 * @author Lion Li
 */
@Validated
@RequiredArgsConstructor
@RestController
public class SysPostController extends BaseController {

    private final ISysPostService postService;
    private final ISysDeptService deptService;
    private final TaskAssigneeService taskAssigneeService;

    /**
     * 获取岗位列表
     */
    @SaCheckPermission("system:post:list")
    @GetMapping("/post/list")
    public R<PageResult<SysPostVo>> list(SysPostBo post, PageQuery pageQuery) {
        return R.ok(postService.selectPagePostList(post, pageQuery));
    }

    /**
     * 导出岗位列表
     */
    @Log(title = "岗位管理", businessType = BusinessType.EXPORT)
    @SaCheckPermission("system:post:export")
    @PostMapping("/post/export")
    public void export(SysPostBo post, HttpServletResponse response) {
        List<SysPostVo> list = postService.selectPostList(post);
        ExcelBuilder.of(list, SysPostVo.class).sheetName("岗位数据").toResponse(response);
    }

    /**
     * 根据岗位编号获取详细信息
     *
     * @param postId 岗位ID
     */
    @SaCheckPermission("system:post:query")
    @GetMapping(value = "/post/{postId}")
    public R<SysPostVo> getInfo(@PathVariable Long postId) {
        return R.ok(postService.selectPostById(postId));
    }

    /**
     * 新增岗位
     */
    @SaCheckPermission("system:post:add")
    @Log(title = "岗位管理", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/post")
    public R<Void> add(@Validated @RequestBody SysPostBo post) {
        if (!postService.checkPostNameUnique(post)) {
            return R.fail("新增岗位'" + post.getPostName() + "'失败，岗位名称已存在");
        } else if (!postService.checkPostCodeUnique(post)) {
            return R.fail("新增岗位'" + post.getPostName() + "'失败，岗位编码已存在");
        }
        return toAjax(postService.insertPost(post));
    }

    /**
     * 修改岗位
     */
    @SaCheckPermission("system:post:edit")
    @Log(title = "岗位管理", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/post")
    public R<Void> edit(@Validated @RequestBody SysPostBo post) {
        if (!postService.checkPostNameUnique(post)) {
            return R.fail("修改岗位'" + post.getPostName() + "'失败，岗位名称已存在");
        } else if (!postService.checkPostCodeUnique(post)) {
            return R.fail("修改岗位'" + post.getPostName() + "'失败，岗位编码已存在");
        } else if (SystemConstants.DISABLE.equals(post.getStatus())
            && postService.countUserPostById(post.getPostId()) > 0) {
            return R.fail("该岗位下存在已分配用户，不能禁用!");
        }
        return toAjax(postService.updatePost(post));
    }

    /**
     * 删除岗位
     *
     * @param postIds 岗位ID串
     */
    @SaCheckPermission("system:post:remove")
    @Log(title = "岗位管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/post/{postIds}")
    public R<Void> remove(@PathVariable Long[] postIds) {
        return toAjax(postService.deletePostByIds(Arrays.asList(postIds)));
    }

    /**
     * 获取岗位选择框列表
     *
     * @param postIds 岗位ID串
     * @param deptId  部门id
     */
    @SaCheckPermission("system:post:query")
    @GetMapping("/post/optionselect")
    public R<List<SysPostVo>> optionselect(@RequestParam(required = false) Long[] postIds, @RequestParam(required = false) Long deptId) {
        List<SysPostVo> list = new ArrayList<>();
        if (ObjectUtil.isNotNull(deptId)) {
            SysPostBo post = new SysPostBo();
            post.setDeptId(deptId);
            list = postService.selectPostList(post);
        } else if (postIds != null) {
            list = postService.selectPostByIds(List.of(postIds));
        }
        return R.ok(list);
    }

    /**
     * 获取部门树列表
     */
    @SaCheckPermission("system:post:list")
    @GetMapping("/post/deptTree")
    public R<List<Tree<Long>>> deptTree(SysDeptBo dept) {
        return R.ok(deptService.selectDeptTreeList(dept));
    }

    @Hidden
    @PostMapping("/post/selectPostNamesByIds")
    public R<Map<Long, String>> selectPostNamesByIds(@RequestBody Collection<Long> postIds) {
        return R.data(postService.selectPostNamesByIds(postIds));
    }

    @Hidden
    @PostMapping("/post/assignees")
    public R<TaskAssigneeVo> selectPostsByTaskAssigneeList(@RequestBody TaskAssigneeQuery taskQuery) {
        return R.data(taskAssigneeService.selectPostsByTaskAssigneeList(taskQuery));
    }
}
