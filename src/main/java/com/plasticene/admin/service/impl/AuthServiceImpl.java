package com.plasticene.admin.service.impl;

import com.alibaba.fastjson.JSON;
import com.plasticene.admin.constant.AuthConstant;
import com.plasticene.admin.entity.User;
import com.plasticene.admin.model.vo.LoginVO;
import com.plasticene.admin.properties.AuthProperties;
import com.plasticene.admin.service.AuthService;
import com.plasticene.admin.service.UserRoleService;
import com.plasticene.admin.service.UserService;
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


    @Override
    public LoginVO login(String username, String password) {
        User user = userService.getUserByUsername(username);
        if (Objects.isNull(user)) {
            throw new BizException("用户名不存在");
        }
        if (!Objects.equals(password, user.getPassword())) {
            throw new BizException("密码错误");
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        LoginUser loginUser = PtcBeanUtils.copy(user, LoginUser.class);
        loginUser.setRoleIds(userRoleService.listRoleIdByUserId(user.getId()));
        loginUser.setAccessToken(token);
        loginUser.setExpireTime(LocalDateTime.now().plusMinutes(authProperties.getTokenExpireTime()));
        stringRedisTemplate.opsForValue().set(AuthConstant.LOGIN_TOKEN + token, JSON.toJSONString(loginUser),
                authProperties.getTokenExpireTime(), TimeUnit.HOURS);
        return PtcBeanUtils.copy(loginUser, LoginVO.class);
    }

    @Override
    public void logout() {
        LoginUser loginUser = LoginUserHolder.get();
        String accessToken = loginUser.getAccessToken();
        stringRedisTemplate.delete(AuthConstant.LOGIN_TOKEN + accessToken);
    }

}
