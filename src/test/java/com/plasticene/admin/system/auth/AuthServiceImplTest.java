package com.plasticene.admin.system.auth;

import com.alibaba.fastjson.JSON;
import com.plasticene.admin.system.user.entity.User;
import com.plasticene.admin.system.auth.properties.AuthProperties;
import com.plasticene.admin.system.user.service.UserRoleService;
import com.plasticene.admin.system.user.service.UserService;
import com.plasticene.admin.system.auth.service.impl.AuthServiceImpl;
import com.plasticene.boot.common.user.LoginUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 登录用户上下文测试
 *
 * @author ZFJ
 * @since 2026-09-14
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @InjectMocks
    private AuthServiceImpl authService;
    @Mock
    private UserService userService;
    @Mock
    private UserRoleService userRoleService;
    @Mock
    private StringRedisTemplate stringRedisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;
    @Mock
    private AuthProperties authProperties;

    @Test
    void shouldStoreRoleIdsInLoginContext() {
        User user = new User();
        user.setId(8L);
        user.setUsername("admin");
        user.setPassword("password");
        when(userService.getUserByUsername("admin")).thenReturn(user);
        when(userRoleService.listRoleIdByUserId(8L)).thenReturn(List.of(2L, 5L));
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(authProperties.getTokenExpireTime()).thenReturn(120);

        authService.login("admin", "password");

        ArgumentCaptor<String> jsonCaptor = ArgumentCaptor.forClass(String.class);
        verify(valueOperations).set(anyString(), jsonCaptor.capture(), eq(120L), eq(TimeUnit.MINUTES));
        LoginUser loginUser = JSON.parseObject(jsonCaptor.getValue(), LoginUser.class);
        assertEquals(List.of(2L, 5L), loginUser.getRoleIds());
    }
}
