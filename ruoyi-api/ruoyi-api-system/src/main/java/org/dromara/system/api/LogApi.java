package org.dromara.system.api;

import org.dromara.common.core.domain.R;
import org.dromara.system.api.domain.bo.SysLoginInfoBo;
import org.dromara.system.api.domain.bo.SysOperLogBo;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

/**
 * 日志服务
 *
 * @author Lion Li
 */
@HttpExchange
public interface LogApi {

    /**
     * 保存系统日志
     *
     * @param sysOperLog 日志实体
     */
    @PostExchange("/operlog/record")
    R<Void> saveLog(@RequestBody SysOperLogBo sysOperLog);

    /**
     * 保存访问记录
     *
     * @param sysLoginInfo 访问实体
     */
    @PostExchange("/loginInfo/record")
    R<Void> saveLoginInfo(@RequestBody SysLoginInfoBo sysLoginInfo);

}
