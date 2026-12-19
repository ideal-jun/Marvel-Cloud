package org.dromara.system.api;

import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.exception.user.UserException;
import org.dromara.system.api.domain.bo.PasswordLoginRequest;
import org.dromara.system.api.domain.bo.RegisterUserRequest;
import org.dromara.system.api.domain.vo.UserSummaryVo;
import org.dromara.system.api.model.LoginUser;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 用户服务
 *
 * @author Lion Li
 */
@HttpExchange
public interface UserApi {

    /**
     * 校验密码并返回登录信息
     *
     * @param request 登录凭据
     * @return 密码错误时返回空数据，由认证服务记录失败次数
     */
    @PostExchange("/user/loginByUsername")
    R<LoginUser> authenticate(@RequestBody PasswordLoginRequest request) throws UserException;

    /**
     * 注册用户信息
     *
     * @param registration 用户信息
     * @return 结果
     */
    @PostExchange("/user/register")
    R<Boolean> registerUserInfo(@RequestBody RegisterUserRequest registration) throws UserException, ServiceException;

    /**
     * 通过userId查询用户账户
     *
     * @param userId 用户id
     * @return 结果
     */
    @PostExchange("/user/selectUserNameById")
    R<String> selectUserNameById(@RequestBody Long userId);

    /**
     * 通过用户ID查询用户昵称
     *
     * @param userId 用户ID
     * @return 用户昵称
     */
    @PostExchange("/user/selectNicknameById")
    R<String> selectNicknameById(@RequestBody Long userId);

    /**
     * 通过用户ID查询用户手机号
     *
     * @param userId 用户id
     * @return 用户手机号
     */
    @PostExchange("/user/selectPhonenumberById")
    R<String> selectPhonenumberById(@RequestBody Long userId);

    /**
     * 通过用户ID查询用户邮箱
     *
     * @param userId 用户id
     * @return 用户邮箱
     */
    @PostExchange("/user/selectEmailById")
    R<String> selectEmailById(@RequestBody Long userId);

    /**
     * 更新用户信息
     *
     * @param userId 用户ID
     * @param ip     IP地址
     */
    default void recordLoginInfo(Long userId, String ip) {
        recordLoginInfo(new RecordLoginInfoRequest(userId, ip)).checkedData();
    }

    record RecordLoginInfoRequest(Long userId, String ip) {
    }

    @PostExchange("/user/recordLogin")
    R<Void> recordLoginInfo(@RequestBody RecordLoginInfoRequest request);

    /**
     * 通过用户ID查询用户列表
     *
     * @param userIds 用户ids
     * @return 用户列表
     */
    @PostExchange("/user/batch")
    R<List<UserSummaryVo>> selectListByIds(@RequestBody Collection<Long> userIds);

    /**
     * 通过角色ID查询用户ID
     *
     * @param roleIds 角色ids
     * @return 用户ids
     */
    @PostExchange("/user/selectUserIdsByRoleIds")
    R<List<Long>> selectUserIdsByRoleIds(@RequestBody Collection<Long> roleIds);

    /**
     * 通过部门ID查询用户
     *
     * @param deptIds 部门ids
     * @return 用户
     */
    @PostExchange("/user/selectUsersByDeptIds")
    R<List<UserSummaryVo>> selectUsersByDeptIds(@RequestBody Collection<Long> deptIds);

    /**
     * 通过部门ID查询用户ID
     *
     * @param deptIds 部门ids
     * @return 用户ids
     */
    @PostExchange("/user/selectUserIdsByDeptIds")
    R<List<Long>> selectUserIdsByDeptIds(@RequestBody Collection<Long> deptIds);

    /**
     * 通过岗位ID查询用户ID
     *
     * @param postIds 岗位ids
     * @return 用户ids
     */
    @PostExchange("/user/selectUserIdsByPostIds")
    R<List<Long>> selectUserIdsByPostIds(@RequestBody Collection<Long> postIds);

    /**
     * 根据用户 ID 列表查询用户昵称映射关系
     *
     * @param userIds 用户 ID 列表
     * @return Map，其中 key 为用户 ID，value 为对应的用户昵称
     */
    @PostExchange("/user/selectUserNicksByIds")
    R<Map<Long, String>> selectUserNicksByIds(@RequestBody Collection<Long> userIds);

}
