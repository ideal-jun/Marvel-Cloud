package org.dromara.system.api;

import org.dromara.common.core.domain.R;
import org.dromara.system.api.domain.bo.TaskAssigneeQuery;
import org.dromara.system.api.domain.vo.TaskAssigneeVo;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

/**
 * 工作流设计器获取任务执行人
 *
 * @author Lion Li
 */
@HttpExchange
public interface TaskAssigneeApi {

    /**
     * 查询角色并返回任务指派的列表，支持分页
     *
     * @param taskQuery 查询条件
     * @return 办理人
     */
    @PostExchange("/role/assignees")
    R<TaskAssigneeVo> selectRolesByTaskAssigneeList(@RequestBody TaskAssigneeQuery taskQuery);

    /**
     * 查询岗位并返回任务指派的列表，支持分页
     *
     * @param taskQuery 查询条件
     * @return 办理人
     */
    @PostExchange("/post/assignees")
    R<TaskAssigneeVo> selectPostsByTaskAssigneeList(@RequestBody TaskAssigneeQuery taskQuery);

    /**
     * 查询部门并返回任务指派的列表，支持分页
     *
     * @param taskQuery 查询条件
     * @return 办理人
     */
    @PostExchange("/dept/assignees")
    R<TaskAssigneeVo> selectDeptsByTaskAssigneeList(@RequestBody TaskAssigneeQuery taskQuery);

    /**
     * 查询用户并返回任务指派的列表，支持分页
     *
     * @param taskQuery 查询条件
     * @return 办理人
     */
    @PostExchange("/user/assignees")
    R<TaskAssigneeVo> selectUsersByTaskAssigneeList(@RequestBody TaskAssigneeQuery taskQuery);

}
