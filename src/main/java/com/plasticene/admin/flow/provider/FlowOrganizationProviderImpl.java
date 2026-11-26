package com.plasticene.admin.flow.provider;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.plasticene.admin.system.dept.entity.Dept;
import com.plasticene.admin.system.dept.service.DeptService;
import com.plasticene.admin.system.role.entity.Role;
import com.plasticene.admin.system.role.service.RoleService;
import com.plasticene.admin.system.user.entity.User;
import com.plasticene.admin.system.user.service.UserService;
import com.plasticene.boot.flow.core.api.spi.FlowOrganizationProvider;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * 按组织查询本地系统设置数据，供流程展示及审批人校验使用。
 * @author ZFJ
 * @since 2026-11-26
 */
@Component
public class FlowOrganizationProviderImpl implements FlowOrganizationProvider {
    private final UserService users;
    private final DeptService departments;
    private final RoleService roles;

    public FlowOrganizationProviderImpl(UserService users, DeptService departments, RoleService roles) {
        this.users = users;
        this.departments = departments;
        this.roles = roles;
    }

    /** 查询指定组织的全部用户名称，包括停用用户以支持历史展示。 */
    @Override
    public Map<Long, String> getUserMap(Long orgId) {
        return userMap(orgId, false);
    }

    /** 查询指定组织的启用用户，供审批人有效性检查使用。 */
    @Override
    public Map<Long, String> getActiveUserMap(Long orgId) {
        return userMap(orgId, true);
    }

    /** 查询指定组织的部门名称，不依赖请求线程中的登录上下文。 */
    @Override
    public Map<Long, String> getDeptMap(Long orgId) {
        requireOrganization(orgId);
        return departments.list(Wrappers.<Dept>lambdaQuery().eq(Dept::getOrgId, orgId))
                .stream().collect(Collectors.toMap(Dept::getId, Dept::getName));
    }

    /** 查询指定组织的角色名称，不跨组织读取系统数据。 */
    @Override
    public Map<Long, String> getRoleMap(Long orgId) {
        requireOrganization(orgId);
        return roles.list(Wrappers.<Role>lambdaQuery().eq(Role::getOrgId, orgId))
                .stream().collect(Collectors.toMap(Role::getId, Role::getName));
    }

    private Map<Long, String> userMap(Long orgId, boolean activeOnly) {
        requireOrganization(orgId);
        return users.list(Wrappers.<User>lambdaQuery().eq(User::getOrgId, orgId)
                        .eq(activeOnly, User::getStatus, 1))
                .stream().collect(Collectors.toMap(User::getId, User::getNickname));
    }

    private void requireOrganization(Long orgId) {
        if (orgId == null) {
            throw new IllegalArgumentException("缺少组织标识");
        }
    }
}
