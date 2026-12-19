package com.marvel.system.service;

import lombok.RequiredArgsConstructor;
import com.marvel.common.core.domain.R;
import com.marvel.system.api.LogApi;
import com.marvel.system.api.domain.bo.SysLoginInfoBo;
import com.marvel.system.api.domain.bo.SysOperLogBo;
import org.springframework.stereotype.Service;

/**
 * 操作日志记录
 *
 * @author Lion Li
 */
@RequiredArgsConstructor
@Service
public class AuditLogService implements LogApi {

    private final ISysOperLogService operLogService;
    private final ISysLoginInfoService loginInfoService;

    /**
     * 保存系统日志
     *
     * @param operLog 日志实体
     */
    @Override
    public R<Void> saveLog(SysOperLogBo operLog) {
        operLogService.insertOperlog(operLog);
        return R.ok();
    }

    /**
     * 保存访问记录
     *
     * @param loginInfo 访问实体
     */
    @Override
    public R<Void> saveLoginInfo(SysLoginInfoBo loginInfo) {
        loginInfoService.insertLoginInfo(loginInfo);
        return R.ok();
    }
}
