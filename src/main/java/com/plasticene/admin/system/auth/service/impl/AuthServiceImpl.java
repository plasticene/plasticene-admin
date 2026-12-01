package com.plasticene.admin.system.auth.service.impl;

import com.alibaba.fastjson.JSON;
import com.plasticene.admin.system.auth.constant.AuthConstant;
import com.plasticene.admin.system.user.entity.User;
import com.plasticene.admin.system.auth.model.vo.LoginVO;
import com.plasticene.admin.system.auth.properties.AuthProperties;
import com.plasticene.admin.system.auth.service.AuthService;
import com.plasticene.admin.system.user.service.UserRoleService;
import com.plasticene.admin.system.user.service.UserService;
import com.plasticene.boot.common.exception.BizException;
import com.plasticene.boot.common.user.LoginUser;
import com.plasticene.boot.common.user.LoginUserHolder;
import com.plasticene.boot.common.utils.PtcBeanUtils;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * @author ZFJ
 * @since 2025/12/10
 */
@Service
public class AuthServiceImpl implements AuthService {
    @Resource
    private UserService userService;
    @Resource
    private UserRoleService userRoleService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private AuthProperties authProperties;


    /**
     * 验证用户名和密码，为通过认证的用户签发登录令牌。
     */
    @Override
    public LoginVO login(String username, String password) {
        User user = userService.getUserByUsername(username);
        if (Objects.isNull(user) || !Objects.equals(password, user.getPassword())) {
            throw BizException.localized("admin.auth.invalidCredentials", "用户名或者密码错误");
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        LoginUser loginUser = PtcBeanUtils.copy(user, LoginUser.class);
        loginUser.setRoleIds(userRoleService.listRoleIdByUserId(user.getId()));
        loginUser.setAccessToken(token);
        loginUser.setExpireTime(LocalDateTime.now().plusMinutes(authProperties.getTokenExpireTime()));
        stringRedisTemplate.opsForValue().set(AuthConstant.LOGIN_TOKEN + token, JSON.toJSONString(loginUser),
                authProperties.getTokenExpireTime(), TimeUnit.MINUTES);
        return PtcBeanUtils.copy(loginUser, LoginVO.class);
    }

    @Override
    public void logout() {
        LoginUser loginUser = LoginUserHolder.get();
        String accessToken = loginUser.getAccessToken();
        stringRedisTemplate.delete(AuthConstant.LOGIN_TOKEN + accessToken);
    }

}
