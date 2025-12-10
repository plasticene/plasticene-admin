package com.plasticene.admin.service.impl;

import com.alibaba.fastjson.JSON;
import com.plasticene.admin.constant.AuthConstant;
import com.plasticene.admin.entity.User;
import com.plasticene.admin.model.vo.LoginVO;
import com.plasticene.admin.service.AuthService;
import com.plasticene.admin.service.UserService;
import com.plasticene.boot.common.exception.BizException;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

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
    private StringRedisTemplate stringRedisTemplate;


    @Override
    public LoginVO login(String username, String password) {
        User user = userService.getUserByUsername(username);
        if (Objects.isNull(user)) {
            throw new BizException("用户名不存在");
        }
        if (!Objects.equals(password, user.getPassword())) {
            throw new BizException("密码错误");
        }
        LoginVO loginVO = new LoginVO();
        loginVO.setId(user.getId());
        loginVO.setUsername(user.getUsername());
        String token = UUID.randomUUID().toString().replace("-", "");
        loginVO.setToken(token);
        stringRedisTemplate.opsForValue().set(AuthConstant.TOKEN_KEY + token, JSON.toJSONString(loginVO),
                2, TimeUnit.HOURS);
        return loginVO;
    }

}
