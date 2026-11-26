package com.plasticene.admin.flow.provider;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.plasticene.admin.system.dept.entity.Dept;
import com.plasticene.admin.system.dept.service.DeptService;
import com.plasticene.admin.system.role.entity.Role;
import com.plasticene.admin.system.role.service.RoleService;
import com.plasticene.admin.system.user.entity.User;
import com.plasticene.admin.system.user.service.UserService;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 验证本地组织适配显式约束租户和启用状态，无需 HTTP 登录上下文。
 * @author ZFJ
 * @since 2026-11-26
 */
class FlowOrganizationProviderImplTest {
    private final UserService users = mock(UserService.class);
    private final DeptService departments = mock(DeptService.class);
    private final RoleService roles = mock(RoleService.class);
    private final FlowOrganizationProviderImpl provider = new FlowOrganizationProviderImpl(users, departments, roles);

    @BeforeEach
    void prepareMetadata() {
        for (Class<?> entity : List.of(User.class, Dept.class, Role.class)) {
            var assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "test");
            assistant.setCurrentNamespace(entity.getName());
            TableInfoHelper.initTableInfo(assistant, entity);
        }
    }

    @Test
    void shouldQueryHistoricalAndActiveUsersInRequestedOrganization() {
        var user = new User();
        user.setId(8L);
        user.setNickname("申请人");
        when(users.list(any(LambdaQueryWrapper.class))).thenAnswer(invocation -> {
            LambdaQueryWrapper<?> query = invocation.getArgument(0);
            assertTrue(query.getSqlSegment().contains("org_id ="));
            assertTrue(query.getParamNameValuePairs().containsValue(3L));
            boolean active = query.getSqlSegment().contains("status =");
            if (active) {
                assertTrue(query.getParamNameValuePairs().containsValue(1));
            } else {
                assertFalse(query.getParamNameValuePairs().containsValue(1));
            }
            return active ? List.of() : List.of(user);
        });
        assertEquals(Map.of(8L, "申请人"), provider.getUserMap(3L));
        assertEquals(Map.of(), provider.getActiveUserMap(3L));
    }

    @Test
    void shouldScopeDepartmentsAndRolesToRequestedOrganization() {
        when(departments.list(any(LambdaQueryWrapper.class))).thenAnswer(invocation -> {
            LambdaQueryWrapper<?> query = invocation.getArgument(0);
            assertTrue(query.getSqlSegment().contains("org_id ="));
            assertTrue(query.getParamNameValuePairs().containsValue(4L));
            return List.of();
        });
        when(roles.list(any(LambdaQueryWrapper.class))).thenAnswer(invocation -> {
            LambdaQueryWrapper<?> query = invocation.getArgument(0);
            assertTrue(query.getSqlSegment().contains("org_id ="));
            assertTrue(query.getParamNameValuePairs().containsValue(4L));
            return List.of();
        });
        assertEquals(Map.of(), provider.getDeptMap(4L));
        assertEquals(Map.of(), provider.getRoleMap(4L));
    }

    @Test
    void shouldRejectMissingOrganizationBeforeQuerying() {
        assertThrows(IllegalArgumentException.class, () -> provider.getUserMap(null));
        assertThrows(IllegalArgumentException.class, () -> provider.getActiveUserMap(null));
        assertThrows(IllegalArgumentException.class, () -> provider.getDeptMap(null));
        assertThrows(IllegalArgumentException.class, () -> provider.getRoleMap(null));
        verifyNoInteractions(users, departments, roles);
    }
}
