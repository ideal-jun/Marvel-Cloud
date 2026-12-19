package com.marvel.system.controller.monitor;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.lock.annotation.Lock4j;
import jakarta.servlet.http.HttpServletResponse;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import com.marvel.common.core.domain.PageResult;
import com.marvel.common.core.domain.R;
import com.marvel.common.excel.utils.ExcelBuilder;
import com.marvel.common.log.annotation.Log;
import com.marvel.common.log.enums.BusinessType;
import com.marvel.common.mybatis.core.page.PageQuery;
import com.marvel.common.web.core.BaseController;
import com.marvel.system.api.domain.bo.SysOperLogBo;
import com.marvel.system.domain.vo.SysOperLogVo;
import com.marvel.system.service.AuditLogService;
import com.marvel.system.service.ISysOperLogService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 操作日志记录
 *
 * @author Lion Li
 */
@Validated
@RequiredArgsConstructor
@RestController
public class SysOperlogController extends BaseController {

    private final ISysOperLogService operLogService;
    private final AuditLogService auditLogService;

    /**
     * 获取操作日志记录列表
     */
    @SaCheckPermission("monitor:operlog:list")
    @GetMapping("/operlog/list")
    public R<PageResult<SysOperLogVo>> list(SysOperLogBo operLog, PageQuery pageQuery) {
        return R.ok(operLogService.selectPageOperLogList(operLog, pageQuery));
    }

    /**
     * 导出操作日志记录列表
     */
    @Log(title = "操作日志", businessType = BusinessType.EXPORT)
    @SaCheckPermission("monitor:operlog:export")
    @PostMapping("/operlog/export")
    public void export(SysOperLogBo operLog, HttpServletResponse response) {
        List<SysOperLogVo> list = operLogService.selectOperLogList(operLog);
        ExcelBuilder.of(list, SysOperLogVo.class).sheetName("操作日志").toResponse(response);
    }

    /**
     * 批量删除操作日志记录
     *
     * @param operIds 日志ids
     */
    @Log(title = "操作日志", businessType = BusinessType.DELETE)
    @SaCheckPermission("monitor:operlog:remove")
    @DeleteMapping("/operlog/{operIds}")
    public R<Void> remove(@PathVariable Long[] operIds) {
        return toAjax(operLogService.deleteOperLogByIds(operIds));
    }

    /**
     * 清理操作日志记录
     */
    @SaCheckPermission("monitor:operlog:remove")
    @Log(title = "操作日志", businessType = BusinessType.CLEAN)
    @Lock4j
    @DeleteMapping("/operlog/clean")
    public R<Void> clean() {
        operLogService.cleanOperLog();
        return R.ok();
    }

    @Hidden
    @PostMapping("/operlog/record")
    public R<Void> saveLog(@RequestBody SysOperLogBo sysOperLog) {
        return auditLogService.saveLog(sysOperLog);
    }
}
