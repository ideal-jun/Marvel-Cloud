package org.dromara.common.log.event;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.constant.Constants;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.ServletUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.core.utils.ip.AddressUtils;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.system.api.ClientApi;
import org.dromara.system.api.LogApi;
import org.dromara.system.api.domain.bo.SysLoginInfoBo;
import org.dromara.system.api.domain.bo.SysOperLogBo;
import org.dromara.system.api.domain.vo.LoginClientVo;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 异步调用日志服务
 *
 * @author ruoyi
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class LogEventListener {

    private final LogApi logApi;
    private final ClientApi clientApi;

    /**
     * 保存系统日志记录
     */
    @EventListener
    public void saveLog(OperLogEvent operLogEvent) {
        SysOperLogBo sysOperLog = BeanUtil.toBean(operLogEvent, SysOperLogBo.class);
        try {
            logApi.saveLog(sysOperLog).checkedData();
        } catch (ServiceException e) {
            log.warn("操作日志写入失败，状态码 {}", e.getCode());
        }
    }

    /**
     * 保存系统访问记录
     */
    @EventListener
    public void saveLoginInfo(LoginInfoEvent loginInfoEvent) {
        HttpServletRequest request = ServletUtils.getRequest();
        final UserAgent userAgent = UserAgentUtil.parse(request.getHeader("User-Agent"));
        final String ip = ServletUtils.getClientIP(request);
        // 客户端信息
        String clientId = request.getHeader(LoginHelper.CLIENT_KEY);
        LoginClientVo clientVo = null;
        if (StringUtils.isNotBlank(clientId)) {
            try {
                clientVo = clientApi.queryByClientId(clientId).checkedData();
            } catch (ServiceException e) {
                log.warn("登录日志未获取到客户端信息，状态码 {}", e.getCode());
            }
        }

        String address = AddressUtils.getRealAddressByIP(ip);
        String s = getBlock(ip) +
            address +
            getBlock(loginInfoEvent.getUsername()) +
            getBlock(loginInfoEvent.getStatus()) +
            getBlock(loginInfoEvent.getMessage());
        // 打印信息到日志
        log.info(s, loginInfoEvent.getArgs());
        // 获取客户端操作系统
        String os = userAgent.getOs().getName();
        // 获取客户端浏览器
        String browser = userAgent.getBrowser().getName();
        // 封装对象
        SysLoginInfoBo loginInfo = new SysLoginInfoBo();
        loginInfo.setUserName(loginInfoEvent.getUsername());
        if (ObjectUtil.isNotNull(clientVo)) {
            loginInfo.setClientKey(clientVo.getClientKey());
            loginInfo.setDeviceType(clientVo.getDeviceType());
        }
        loginInfo.setIpaddr(ip);
        loginInfo.setLoginLocation(address);
        loginInfo.setBrowser(browser);
        loginInfo.setOs(os);
        loginInfo.setMsg(loginInfoEvent.getMessage());
        // 日志状态
        if (StringUtils.equalsAny(loginInfoEvent.getStatus(), Constants.LOGIN_SUCCESS, Constants.LOGOUT, Constants.REGISTER)) {
            loginInfo.setStatus(Constants.SUCCESS);
        } else if (Constants.LOGIN_FAIL.equals(loginInfoEvent.getStatus())) {
            loginInfo.setStatus(Constants.FAIL);
        }
        try {
            logApi.saveLoginInfo(loginInfo).checkedData();
        } catch (ServiceException e) {
            log.warn("登录日志写入失败，状态码 {}", e.getCode());
        }
    }

    private String getBlock(Object msg) {
        if (msg == null) {
            msg = "";
        }
        return "[" + msg + "]";
    }

}
