package com.plasticene.admin.system.auth;

import com.alibaba.fastjson.JSON;
import com.plasticene.admin.system.auth.constant.AuthConstant;
import com.plasticene.admin.system.auth.filter.AuthFilter;
import com.plasticene.admin.system.auth.properties.AuthProperties;
import com.plasticene.boot.common.user.LoginUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 验证登录令牌续期时使用配置的分钟数。
 *
 * @author ZFJ
 * @since 2026-12-01
 */
@ExtendWith(MockitoExtension.class)
class AuthFilterTest {

    @InjectMocks
    private AuthFilter authFilter;
    @Mock
    private StringRedisTemplate stringRedisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;
    @Spy
    private AuthProperties authProperties = new AuthProperties();

    @Test
    void renewsRedisLifetimeInMinutes() throws Exception {
        authProperties.setTokenExpireTime(60);
        String token = "test-token";
        String tokenKey = AuthConstant.LOGIN_TOKEN + token;
        LoginUser loginUser = new LoginUser();
        loginUser.setExpireTime(LocalDateTime.now().plusMinutes(5));
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(tokenKey)).thenReturn(JSON.toJSONString(loginUser));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/user/info");
        request.setServletPath("/user/info");
        request.addHeader("accessToken", token);
        MockFilterChain chain = new MockFilterChain();

        authFilter.doFilter(request, new MockHttpServletResponse(), chain);

        assertSame(request, chain.getRequest());
        verify(valueOperations).set(eq(tokenKey), anyString(), eq(60L), eq(TimeUnit.MINUTES));
    }
}
