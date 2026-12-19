package com.marvel.auth.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.stp.parameter.SaLoginParameter;
import lombok.RequiredArgsConstructor;
import com.marvel.auth.domain.vo.LoginVo;
import com.marvel.auth.form.PasswordLoginBody;
import com.marvel.auth.properties.CaptchaProperties;
import com.marvel.common.satoken.utils.LoginHelper;
import com.marvel.system.api.UserApi;
import com.marvel.system.api.domain.bo.PasswordLoginRequest;
import com.marvel.system.api.domain.vo.LoginClientVo;
import com.marvel.system.api.model.LoginUser;
import org.springframework.stereotype.Service;

/**
 * 密码认证策略
 *
 * @author Michelle.Chung
 */
@Service
@RequiredArgsConstructor
public class PasswordLoginService {

    private final CaptchaProperties captchaProperties;

    private final SysLoginService loginService;

    private final UserApi userApi;

    /**
     * 校验验证码和密码，按客户端配置创建登录会话。
     */
    public LoginVo login(PasswordLoginBody loginBody, LoginClientVo client) {
        String username = loginBody.getUsername();
        String password = loginBody.getPassword();
        String code = loginBody.getCode();
        String uuid = loginBody.getUuid();

        // 验证码开关
        if (captchaProperties.getEnabled()) {
            loginService.validateCaptcha(username, code, uuid);
        }
        LoginUser loginUser = loginService.checkLogin(username,
            () -> userApi.authenticate(new PasswordLoginRequest(username, password)).checkedData());
        loginUser.setClientKey(client.getClientKey());
        loginUser.setDeviceType(client.getDeviceType());
        SaLoginParameter model = new SaLoginParameter();
        model.setDeviceType(client.getDeviceType());
        model.setTimeout(client.getTimeout());
        model.setActiveTimeout(client.getActiveTimeout());
        model.setExtra(LoginHelper.CLIENT_KEY, client.getClientId());
        model.setExtra(LoginHelper.CLIENT_ACCESS_PATH_KEY, client.getAccessPath());
        model.setExtra(LoginHelper.CLIENT_IP_WHITELIST_KEY, client.getIpWhitelist());
        // 生成token
        LoginHelper.login(loginUser, model);

        LoginVo loginVo = new LoginVo();
        loginVo.setAccessToken(StpUtil.getTokenValue());
        loginVo.setExpireIn(StpUtil.getTokenTimeout());
        loginVo.setClientId(client.getClientId());
        return loginVo;
    }
}
