package org.dromara.system.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.constant.SystemConstants;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.utils.StreamUtils;
import org.dromara.system.api.DeptApi;
import org.dromara.system.api.domain.vo.DeptSummaryVo;
import org.dromara.system.domain.SysDept;
import org.dromara.system.domain.vo.SysDeptVo;
import org.dromara.system.mapper.SysDeptMapper;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 部门服务
 *
 * @author Lion Li
 */
@RequiredArgsConstructor
@Service
public class DepartmentLookupService implements DeptApi {

    private final ISysDeptService deptService;
    private final SysDeptMapper deptMapper;

    /**
     * 通过部门ID查询部门名称
     *
     * @param deptIds 部门ID串逗号分隔
     * @return 部门名称串逗号分隔
     */
    @Override
    public R<String> selectDeptNameByIds(String deptIds) {
        return R.data(deptService.selectDeptNameByIds(deptIds));
    }

    /**
     * 根据部门ID查询部门负责人
     *
     * @param deptId 部门ID，用于指定需要查询的部门
     * @return 返回该部门的负责人ID
     */
    @Override
    public R<Long> selectDeptLeaderById(Long deptId) {
        SysDeptVo vo = deptService.selectDeptById(deptId);
        return R.data(ObjectUtil.isNull(vo) ? null : vo.getLeader());
    }

    /**
     * 查询部门
     *
     * @return 部门列表
     */
    @Override
    public R<List<DeptSummaryVo>> selectDeptsByList() {
        List<SysDeptVo> list = deptMapper.lambda()
            .select(SysDept::getDeptId, SysDept::getDeptName, SysDept::getParentId)
            .eq(SysDept::getStatus, SystemConstants.NORMAL)
            .voList();
        return R.data(BeanUtil.copyToList(list, DeptSummaryVo.class));
    }

    /**
     * 根据部门 ID 列表查询部门名称映射关系
     *
     * @param deptIds 部门 ID 列表
     * @return Map，其中 key 为部门 ID，value 为对应的部门名称
     */
    @Override
    public R<Map<Long, String>> selectDeptNamesByIds(Collection<Long> deptIds) {
        if (CollUtil.isEmpty(deptIds)) {
            return R.data(Collections.emptyMap());
        }
        List<SysDept> list = deptMapper.lambda()
            .select(SysDept::getDeptId, SysDept::getDeptName)
            .in(SysDept::getDeptId, deptIds)
            .list();
        return R.data(StreamUtils.toMap(list, SysDept::getDeptId, SysDept::getDeptName));
    }

}
