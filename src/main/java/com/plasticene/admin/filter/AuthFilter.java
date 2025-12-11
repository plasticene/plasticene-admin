package com.plasticene.admin.filter;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.plasticene.admin.constant.AuthConstant;
import com.plasticene.admin.properties.AuthProperties;
import com.plasticene.boot.common.enums.ResponseCodeEnum;
import com.plasticene.boot.common.pojo.ResponseVO;
import com.plasticene.boot.common.user.LoginUser;
import com.plasticene.boot.common.user.LoginUserHolder;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author ZFJ
 * @since 2025/12/11
 */
@Component
@Slf4j
public class AuthFilter extends OncePerRequestFilter {
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private AuthProperties authProperties;

    private static final String TOKEN_KEY = "token";



    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request,
                                    @NotNull HttpServletResponse response,
                                    @NotNull FilterChain filterChain) {

        try {
            // 跳过登录认证校验
            boolean ignore = ignoreAuthentication(request);
            if (ignore) {
                filterChain.doFilter(request, response);
                return;
            }
            // 获取token
            String token = getRequestToken(request);
            if (StrUtil.isBlank(token)) {
                unauthorized(response);
                return;
            }
            // 获取登录用户信息
            String userInfo = stringRedisTemplate.opsForValue().get(AuthConstant.LOGIN_TOKEN + token);
            if (StrUtil.isBlank(userInfo)) {
                unauthorized(response);
                return;
            }
            // 设置登录用户信息上下文
            LoginUser loginUser = JSON.parseObject(userInfo, LoginUser.class);
            LoginUserHolder.set(loginUser);
            // 续期
            if (authProperties.isRenew()) {
                LocalDateTime expireTime = loginUser.getExpireTime();
                int minutes = authProperties.getRenewRate().multiply(BigDecimal.valueOf(authProperties.getTokenExpireTime())).intValue();
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime nextTime = now.plusMinutes(minutes);
                if (expireTime.isBefore(nextTime)) {
                    loginUser.setExpireTime(now.plusMinutes(authProperties.getTokenExpireTime()));
                    stringRedisTemplate.opsForValue().set(AuthConstant.LOGIN_TOKEN + token, JSON.toJSONString(loginUser),
                            authProperties.getTokenExpireTime(), TimeUnit.HOURS);
                }
            }
            filterChain.doFilter(request, response);
        } catch (Exception e) {
            log.error("auth error: ", e);
        } finally {
            LoginUserHolder.remove();
        }
    }

    private boolean ignoreAuthentication(HttpServletRequest request) {
        String currentUrl = request.getMethod() + request.getServletPath();
        AntPathMatcher matcher = new AntPathMatcher();
        for (String pattern : authProperties.getSkipUrls()) {
            if (matcher.match(pattern, currentUrl)) {
                return true;
            }
        }
        return false;
    }

    private String getRequestToken(HttpServletRequest request) {
        // 从header中查找
        String token = request.getHeader(TOKEN_KEY);
        if (StrUtil.isNotBlank(token)) {
            return token;
        }
        // header中没有，从parameter请求参数中获取
        token = request.getParameter(TOKEN_KEY);
        if (StrUtil.isNotBlank(token)) {
            return token;
        }
        // header和parameter中没有，从cookie中获取
        Cookie[] cookies = request.getCookies();
        if (Objects.nonNull(cookies)) {
            for (Cookie cookie : cookies) {
                if (Objects.equals(cookie.getName(), TOKEN_KEY)) {
                    token = cookie.getValue();
                    break;
                }
            }
        }
        return token;
    }

    void unauthorized(HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JSON.toJSONString(ResponseVO.failure(ResponseCodeEnum.UNAUTHORIZED.getCode(),
                ResponseCodeEnum.UNAUTHORIZED.getMsg())));
    }

}
