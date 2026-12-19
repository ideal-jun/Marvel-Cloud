package org.dromara.workflow.api;

import org.dromara.common.core.domain.R;
import org.dromara.workflow.api.domain.CompleteTaskBo;
import org.dromara.workflow.api.domain.StartMessageEventDTO;
import org.dromara.workflow.api.domain.StartProcessBo;
import org.dromara.workflow.api.domain.StartProcessResult;
import org.dromara.workflow.api.domain.StartTimerEventDTO;
import org.dromara.workflow.api.domain.TriggerMessageEventDTO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.DeleteExchange;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.List;
import java.util.Map;

/**
 * 通用 工作流服务
 *
 * @Author ZETA
 * @Date 2024/6/3
 */
@HttpExchange
public interface WorkflowApi {

    /**
     * 运行中的实例 删除程实例，删除历史记录，删除业务与流程关联信息
     *
     * @param businessIds 业务id
     * @return 结果
     */
    @DeleteExchange("/instance/deleteByBusinessIds/{businessIds}")
    R<Void> deleteInstance(@PathVariable("businessIds") List<String> businessIds);

    /**
     * 获取当前流程状态
     *
     * @param taskId 任务id
     * @return 状态
     */
    @PostExchange("/task/businessStatus")
    R<String> getBusinessStatusByTaskId(@RequestBody Long taskId);

    /**
     * 获取当前流程状态
     *
     * @param businessId 业务id
     * @return 状态
     */
    @PostExchange("/instance/businessStatus")
    R<String> getBusinessStatus(@RequestBody String businessId);

    /**
     * 设置流程变量
     *
     * @param instanceId 流程实例id
     * @param variable   流程变量
     */
    default void setVariable(Long instanceId, Map<String, Object> variable) {
        setVariable(new SetVariableRequest(instanceId, variable)).checkedData();
    }

    record SetVariableRequest(Long instanceId, Map<String, Object> variable) {
    }

    @PostExchange("/instance/setVariables")
    R<Void> setVariable(@RequestBody SetVariableRequest request);

    /**
     * 获取流程变量
     *
     * @param instanceId 流程实例id
     */
    @GetExchange("/instance/instanceVariable/{instanceId}")
    R<Map<String, Object>> instanceVariable(@PathVariable("instanceId") Long instanceId);

    /**
     * 按照业务id查询流程实例id
     *
     * @param businessId 业务id
     * @return 结果
     */
    @PostExchange("/instance/idByBusinessId")
    R<Long> getInstanceIdByBusinessId(@RequestBody String businessId);

    /**
     * 启动流程
     *
     * @param startProcess 参数
     * @return 结果
     */
    @PostExchange("/task/startWorkFlow")
    R<StartProcessResult> startWorkFlow(@RequestBody StartProcessBo startProcess);

    /**
     * 办理任务
     *
     * @param completeTask 参数
     * @return 结果
     */
    @PostExchange("/task/completeTask")
    R<Void> completeTask(@RequestBody CompleteTaskBo completeTask);


    /**
     * 办理任务
     *
     * @param taskId  任务ID
     * @param message 办理意见
     * @return 结果
     */
    default boolean completeTask(Long taskId, String message) {
        return completeTask(new CompleteTaskByTaskIdAndMessageRequest(taskId, message)).checkedData();
    }

    record CompleteTaskByTaskIdAndMessageRequest(Long taskId, String message) {
    }

    @PostExchange("/task/completeAsSystem")
    R<Boolean> completeTask(@RequestBody CompleteTaskByTaskIdAndMessageRequest request);

    /**
     * 启动流程并办理第一个任务
     *
     * @param startProcess 参数
     * @return 结果
     */
    @PostExchange("/task/startAndComplete")
    R<Boolean> startCompleteTask(@RequestBody StartProcessBo startProcess);

    /** 按消息启动事件创建流程实例。 */
    @PostExchange("/eventWait/startByMessageEvent")
    R<Long> startByMessageEvent(@RequestBody StartMessageEventDTO request);

    /** 触发流程实例中等待的消息事件。 */
    @PostExchange("/eventWait/triggerMessageEvent")
    R<Long> triggerMessageEvent(@RequestBody TriggerMessageEventDTO request);

    /** 手动触发定时启动事件。 */
    @PostExchange("/eventWait/startByTimerEvent")
    R<Long> startByTimerEvent(@RequestBody StartTimerEventDTO request);

    /** 处理流程实例的错误事件。 */
    default boolean throwInstanceErrorEvent(Long instanceId, String errorCode, String errorMessage) {
        return throwInstanceErrorEvent(new ThrowInstanceErrorEventRequest(instanceId, errorCode, errorMessage)).checkedData();
    }

    record ThrowInstanceErrorEventRequest(Long instanceId, String errorCode, String errorMessage) {
    }

    @PostExchange("/eventWait/throwInstanceErrorEvent")
    R<Boolean> throwInstanceErrorEvent(@RequestBody ThrowInstanceErrorEventRequest request);

    /** 处理待办任务的错误事件。 */
    default boolean throwTaskErrorEvent(Long taskId, String errorCode, String errorMessage) {
        return throwTaskErrorEvent(new ThrowTaskErrorEventRequest(taskId, errorCode, errorMessage)).checkedData();
    }

    record ThrowTaskErrorEventRequest(Long taskId, String errorCode, String errorMessage) {
    }

    @PostExchange("/eventWait/throwTaskErrorEvent")
    R<Boolean> throwTaskErrorEvent(@RequestBody ThrowTaskErrorEventRequest request);

}
