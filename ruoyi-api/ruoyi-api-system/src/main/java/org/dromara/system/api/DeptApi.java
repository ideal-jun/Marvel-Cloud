package org.dromara.system.api;

import org.dromara.common.core.domain.R;
import org.dromara.system.api.domain.vo.DeptSummaryVo;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 部门服务
 *
 * @author Lion Li
 */
@HttpExchange
public interface DeptApi {

    /**
     * 通过部门ID查询部门名称
     *
     * @param deptIds 部门ID串逗号分隔
     * @return 部门名称串逗号分隔
     */
    @PostExchange("/dept/selectDeptNameByIds")
    R<String> selectDeptNameByIds(@RequestBody String deptIds);

    /**
     * 根据部门ID查询部门负责人
     *
     * @param deptId 部门ID，用于指定需要查询的部门
     * @return 返回该部门的负责人ID
     */
    @PostExchange("/dept/selectDeptLeaderById")
    R<Long> selectDeptLeaderById(@RequestBody Long deptId);

    /**
     * 查询部门
     *
     * @return 部门列表
     */
    @PostExchange("/dept/selectDeptsByList")
    R<List<DeptSummaryVo>> selectDeptsByList();

    /**
     * 根据部门 ID 列表查询部门名称映射关系
     *
     * @param deptIds 部门 ID 列表
     * @return Map，其中 key 为部门 ID，value 为对应的部门名称
     */
    @PostExchange("/dept/selectDeptNamesByIds")
    R<Map<Long, String>> selectDeptNamesByIds(@RequestBody Collection<Long> deptIds);

}
