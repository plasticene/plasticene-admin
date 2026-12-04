package com.plasticene.admin.flow.provider;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.plasticene.admin.system.dept.entity.Dept;
import com.plasticene.admin.system.dept.service.DeptService;
import com.plasticene.admin.system.role.entity.Role;
import com.plasticene.admin.system.role.service.RoleService;
import com.plasticene.admin.system.user.dao.UserRoleDAO;
import com.plasticene.admin.system.user.entity.User;
import com.plasticene.admin.system.user.entity.UserRole;
import com.plasticene.admin.system.user.service.UserService;
import com.plasticene.boot.flow.core.api.spi.FlowOrganizationProvider;
import com.plasticene.boot.flow.core.api.spi.FlowTaskAssigneeProvider;
import com.plasticene.boot.flow.core.model.FlowNode;
import com.plasticene.boot.flow.core.model.enums.FlowNodeEnum.AssigneeType;
import com.plasticene.boot.flow.core.model.enums.FlowNodeEnum.Type;
import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * 按组织查询本地系统设置数据，供流程展示及审批人校验使用。
 * @author ZFJ
 * @since 2026-11-26
 */
@Component
public class FlowOrganizationProviderImpl implements FlowOrganizationProvider, FlowTaskAssigneeProvider {
    private final UserService users;
    private final DeptService departments;
    private final RoleService roles;

    @Resource
    private UserRoleDAO userRoles;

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

    /** 按流程定义的固定类型，在当前组织解析人员、角色或部门关系。 */
    @Override
    public List<Long> getAssignees(FlowNode node, Long orgId, Long applicantId) {
        requireOrganization(orgId);
        List<Long> ids = node.getAssigneeList() == null ? List.of() : node.getAssigneeList();
        if (Type.COPY.getCode().equals(node.getType())) {
            return AssigneeType.USER.getCode().equals(node.getAssigneeType()) ? ids : List.of();
        }
        return switch (AssigneeType.fromCode(node.getAssigneeType())) {
            case USER -> ids;
            case ROLE -> getRoleUsers(orgId, ids);
            case START_USER -> List.of(applicantId);
            case START_USER_DIRECT_MANAGER -> {
                Long leaderId = getLeader(orgId, applicantId);
                yield leaderId == null ? List.of() : List.of(leaderId);
            }
            case DEPT_MEMBER -> getDepartmentMembers(orgId, ids);
            case DEPT_LEADER -> getDepartmentLeaders(orgId, ids, 1, false);
            case MULTI_LEVEL_DEPT_LEADER -> getDepartmentLeaders(orgId, ids, node.getLeaderLevel(), true);
            case START_USER_DEPT_LEADER, START_USER_MULTI_LEVEL_DEPT_LEADER -> {
                User applicant = getUser(orgId, applicantId);
                if (applicant == null || applicant.getDeptId() == null) {
                    yield List.of();
                }
                yield getDepartmentLeaders(orgId, List.of(applicant.getDeptId()), node.getLeaderLevel(),
                        AssigneeType.START_USER_MULTI_LEVEL_DEPT_LEADER.getCode().equals(node.getAssigneeType()));
            }
            case START_USER_SELECT, APPROVE_USER_SELECT -> throw new IllegalArgumentException("自选审批人由 FLOW 处理");
        };
    }

    /** 查询员工配置的直属上级 ID。 */
    @Override
    public Long getLeader(Long orgId, Long userId) {
        User user = getUser(orgId, userId);
        return user == null ? null : user.getLeader();
    }

    /** 查询员工所在部门配置的负责人 ID。 */
    @Override
    public Long getDeptLeader(Long orgId, Long userId) {
        User user = getUser(orgId, userId);
        if (user == null || user.getDeptId() == null) {
            return null;
        }
        return getDepartmentLeaders(orgId, List.of(user.getDeptId()), 1, false).stream().findFirst().orElse(null);
    }

    private User getUser(Long orgId, Long userId) {
        requireOrganization(orgId);
        return users.getOne(Wrappers.<User>lambdaQuery().eq(User::getOrgId, orgId).eq(User::getId, userId));
    }

    private List<Long> getRoleUsers(Long orgId, List<Long> roleIds) {
        List<Long> existingIds = roles.list(Wrappers.<Role>lambdaQuery().select(Role::getId)
                        .eq(Role::getOrgId, orgId).in(Role::getId, roleIds))
                .stream().map(Role::getId).toList();
        if (existingIds.isEmpty()) {
            return List.of();
        }
        return userRoles.selectList(Wrappers.<UserRole>lambdaQuery().select(UserRole::getUserId)
                        .eq(UserRole::getOrgId, orgId).in(UserRole::getRoleId, existingIds).orderByAsc(UserRole::getUserId))
                .stream().map(UserRole::getUserId).distinct().toList();
    }

    private List<Long> getDepartmentMembers(Long orgId, List<Long> departmentIds) {
        List<Long> existingIds = departments.list(Wrappers.<Dept>lambdaQuery().select(Dept::getId)
                        .eq(Dept::getOrgId, orgId).in(Dept::getId, departmentIds))
                .stream().map(Dept::getId).toList();
        if (existingIds.isEmpty()) {
            return List.of();
        }
        return users.list(Wrappers.<User>lambdaQuery().select(User::getId)
                        .eq(User::getOrgId, orgId).in(User::getDeptId, existingIds)
                        .eq(User::getStatus, 1).orderByAsc(User::getId))
                .stream().map(User::getId).toList();
    }

    private List<Long> getDepartmentLeaders(Long orgId, List<Long> deptIds, int level, boolean continuous) {
        Map<Long, Dept> deptMap = departments.list(Wrappers.<Dept>lambdaQuery().eq(Dept::getOrgId, orgId))
                .stream().collect(Collectors.toMap(Dept::getId, dept -> dept));
        List<Long> leaders = new ArrayList<>();
        for (Long id : deptIds) {
            // 起始部门为第一级。单级取指定层，连续模式保留逐级顺序。
            Dept dept = deptMap.get(id);
            HashSet<Long> visited = new HashSet<>();
            for (int currentLevel = 1; dept != null && currentLevel <= level
                    && visited.add(dept.getId()); currentLevel++) {
                if ((continuous || currentLevel == level) && dept.getLeader() != null) {
                    leaders.add(dept.getLeader());
                }
                dept = deptMap.get(dept.getParentId());
            }
        }
        return leaders;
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
