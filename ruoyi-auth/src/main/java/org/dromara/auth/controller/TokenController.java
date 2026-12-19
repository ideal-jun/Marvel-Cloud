package org.dromara.auth.controller;

import cn.hutool.core.util.ObjectUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.auth.domain.vo.LoginVo;
import org.dromara.auth.form.PasswordLoginBody;
import org.dromara.auth.form.RegisterBody;
import org.dromara.auth.service.PasswordLoginService;
import org.dromara.auth.service.SysLoginService;
import org.dromara.common.core.constant.SystemConstants;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.DateUtils;
import org.dromara.common.core.utils.MessageUtils;
import org.dromara.common.core.utils.ValidatorUtils;
import org.dromara.common.encrypt.annotation.ApiEncrypt;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.resource.api.MessageApi;
import org.dromara.system.api.ClientApi;
import org.dromara.system.api.ConfigApi;
import org.dromara.system.api.domain.vo.LoginClientVo;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * token 控制
 *
 * @author Lion Li
 */
@Slf4j
@RequiredArgsConstructor
@RestController
public class TokenController {

    private final PasswordLoginService passwordLoginService;
    private final SysLoginService sysLoginService;
    private final ScheduledExecutorService scheduledExecutorService;

    private final ConfigApi configApi;
    private final ClientApi clientApi;
    private final MessageApi messageApi;

    /**
     * 登录方法
     *
     * @param body 登录信息
     * @return 结果
     */
    @ApiEncrypt
    @PostMapping("/login")
    public R<LoginVo> login(@RequestBody String body) {
        PasswordLoginBody loginBody = JsonUtils.parseObject(body, PasswordLoginBody.class);
        ValidatorUtils.validate(loginBody);
        // 授权类型和客户端id
        String clientId = loginBody.getClientId();
        String grantType = loginBody.getGrantType();
        LoginClientVo clientVo = clientApi.queryByClientId(clientId).checkedData();

        // 查询不到 client 或 client 内不包含 grantType
        if (ObjectUtil.isNull(clientVo) || !"password".equals(grantType) || !"password".equals(clientVo.getGrantType())) {
            log.info("客户端id: {} 认证类型：{} 异常!.", clientId, grantType);
            return R.fail(MessageUtils.message("auth.grant.type.error"));
        } else if (!SystemConstants.NORMAL.equals(clientVo.getStatus())) {
            return R.fail(MessageUtils.message("auth.grant.type.blocked"));
        }
        // 登录
        LoginVo loginVo = passwordLoginService.login(loginBody, clientVo);

        Long userId = LoginHelper.getUserId();
        scheduledExecutorService.schedule(() -> {
            try {
                messageApi.publishMessage(List.of(userId), DateUtils.getTodayHour(new Date()) + "好，欢迎登录 RuoYi-Cloud-Plus 后台管理系统");
            } catch (ServiceException e) {
                log.warn("欢迎消息推送失败");
            }
        }, 5, TimeUnit.SECONDS);
        return R.ok(loginVo);
    }

    /**
     * 登出方法
     */
    @PostMapping("/logout")
    public R<Void> logout() {
        sysLoginService.logout();
        return R.ok();
    }

    /**
     * 用户注册
     */
    @ApiEncrypt
    @PostMapping("/register")
    public R<Void> register(@RequestBody RegisterBody registerBody) {
        if (!configApi.selectRegisterEnabled()) {
            return R.fail("当前系统没有开启注册功能！");
        }
        // 用户注册
        sysLoginService.register(registerBody);
        return R.ok();
    }

}
