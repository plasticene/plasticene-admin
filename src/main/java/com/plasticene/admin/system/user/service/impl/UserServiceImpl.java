package com.plasticene.admin.system.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plasticene.admin.system.dept.service.DeptService;
import com.plasticene.admin.system.role.model.vo.RoleVO;
import com.plasticene.admin.system.role.service.RoleService;
import com.plasticene.admin.system.user.dao.UserDAO;
import com.plasticene.admin.system.user.dao.UserRoleDAO;
import com.plasticene.admin.system.user.entity.User;
import com.plasticene.admin.system.user.model.param.UserCreateParam;
import com.plasticene.admin.system.user.model.param.UserPasswordResetParam;
import com.plasticene.admin.system.user.model.param.UserUpdateParam;
import com.plasticene.admin.system.user.model.query.UserQuery;
import com.plasticene.admin.system.user.model.vo.UserVO;
import com.plasticene.admin.system.user.service.UserRoleService;
import com.plasticene.admin.system.user.service.UserService;
import com.plasticene.boot.common.exception.BizException;
import com.plasticene.boot.common.pojo.PageResult;
import com.plasticene.boot.common.user.LoginUser;
import com.plasticene.boot.common.user.LoginUserHolder;
import com.plasticene.boot.common.utils.PtcBeanUtils;
import com.plasticene.boot.mybatis.core.query.PtcLambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-10
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserDAO, User> implements UserService {
    @Resource
    private UserDAO userDAO;
    @Resource
    private UserRoleService userRoleService;
    @Resource
    private UserRoleDAO userRoleDAO;
    @Resource
    private DeptService deptService;
    @Resource
    private RoleService roleService;

    /**
     * 校验用户名唯一性并创建用户。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long create(UserCreateParam param) {
        checkUsernameUnique(param.getUsername(), null);
        User user = PtcBeanUtils.copy(param, User.class);
        user.setOrgId(LoginUserHolder.get().getOrgId());
        try {
            userDAO.insert(user);
        } catch (DuplicateKeyException e) {
            throw BizException.localized("admin.user.duplicateUsername", "用户名已存在");
        }
        return user.getId();
    }

    /**
     * 校验用户归属和用户名唯一性后更新用户资料。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(UserUpdateParam param) {
        LoginUser loginUser = LoginUserHolder.get();
        requireOrganizationUser(param.getId(), loginUser.getOrgId());
        checkUsernameUnique(param.getUsername(), param.getId());
        User user = new User();
        user.setUsername(param.getUsername());
        user.setNickname(param.getNickname());
        user.setMobile(param.getMobile());
        user.setEmail(param.getEmail());
        user.setGender(param.getGender());
        user.setStatus(param.getStatus());
        user.setRemark(param.getRemark());
        user.setDeptId(param.getDeptId());
        try {
            userDAO.update(user, new PtcLambdaQueryWrapper<User>()
                    .eq(User::getId, param.getId()).eq(User::getOrgId, loginUser.getOrgId()));
        } catch (DuplicateKeyException e) {
            throw BizException.localized("admin.user.duplicateUsername", "用户名已存在");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Long> idList) {
        if (CollUtil.isEmpty(idList)) {
            return;
        }
        userDAO.deleteByIds(idList);
    }

    @Override
    public PageResult<UserVO> page(UserQuery query) {
        PtcLambdaQueryWrapper<User> queryWrapper = new PtcLambdaQueryWrapper<>();
        queryWrapper.eqIfPresent(User::getUsername, query.getUsername())
                .likeRightIfPresent(User::getNickname, query.getNickname())
                .likeRightIfPresent(User::getMobile, query.getMobile())
                .eqIfPresent(User::getStatus, query.getStatus())
                .eqIfPresent(User::getDeptId, query.getDeptId())
                .orderByDesc(User::getId);
        PageResult<User> result = userDAO.selectPage(query, queryWrapper);
        List<UserVO> voList = PtcBeanUtils.copyList(result.getList(), UserVO.class);
        List<Long> userIds = voList.stream().map(UserVO::getId).toList();
        Map<Long, List<Long>> userRoleMap = userRoleService.getUserRoleMap(userIds);
        Map<Long, String> deptNameMap = deptService.getDeptNameMap();
        Map<Long, String> roleNameMap = roleService.getRoleNameMap();
        voList.forEach(vo -> {
            vo.setRoleIds(userRoleMap.get(vo.getId()));
            if (CollUtil.isNotEmpty(vo.getRoleIds())) {
                List<String> roleNames = vo.getRoleIds().stream()
                        .map(roleNameMap::get)
                        .filter(Objects::nonNull) // 过滤掉 Map 中找不到的名称，防止 Null 加入 List
                        .collect(Collectors.toList());
                vo.setRoleNames(roleNames);
            }
            vo.setDeptName(deptNameMap.get(vo.getDeptId()));
        });
        return new PageResult<>(voList, result.getTotal(), result.getPages());
    }

    @Override
    public UserVO detail(Long id) {
        User user = userDAO.selectById(id);
        return PtcBeanUtils.copy(user, UserVO.class);
    }

    @Override
    public User getUserByUsername(String username) {
        PtcLambdaQueryWrapper<User> queryWrapper = new PtcLambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        return userDAO.selectOne(queryWrapper);
    }

    @Override
    public UserVO getUserInfo() {
        LoginUser loginUser = LoginUserHolder.get();
        Long userId = loginUser.getId();
        User user = userDAO.selectById(userId);
        UserVO vo = PtcBeanUtils.copy(user, UserVO.class);
        List<RoleVO> roles = userRoleDAO.listRolesByUserId(userId);
        vo.setRoles(roles);
        vo.setRoleIds(roles.stream().map(RoleVO::getId).toList());
        vo.setRoleNames(roles.stream().map(RoleVO::getName).toList());
        return vo;
    }

    /**
     * 校验管理员权限和目标用户归属后重置密码。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void resetPassword(UserPasswordResetParam param) {
        LoginUser loginUser = LoginUserHolder.get();
        User operator = userDAO.selectById(loginUser.getId());
        if (operator == null || !Objects.equals(operator.getIsAdmin(), 1)
                || !Objects.equals(operator.getOrgId(), loginUser.getOrgId())) {
            throw BizException.localized("admin.user.passwordResetForbidden", "仅管理员可以重置用户密码");
        }
        requireOrganizationUser(param.getId(), loginUser.getOrgId());
        User user = new User();
        user.setPassword(param.getPassword());
        userDAO.update(user, new PtcLambdaQueryWrapper<User>()
                .eq(User::getId, param.getId()).eq(User::getOrgId, loginUser.getOrgId()));
    }

    @Override
    public List<UserVO> list(Integer status) {
        LoginUser loginUser = LoginUserHolder.get();
        PtcLambdaQueryWrapper<User> queryWrapper = new PtcLambdaQueryWrapper<>();
        queryWrapper.eq(User::getOrgId, loginUser.getOrgId()).eqIfPresent(User::getStatus, status);
        queryWrapper.orderByDesc(User::getId);
        List<User> users = userDAO.selectList(queryWrapper);
        return PtcBeanUtils.copyList(users, UserVO.class);
    }

    /**
     * 检查用户名是否已被其他用户使用，编辑时排除当前用户。
     */
    private void checkUsernameUnique(String username, Long excludedId) {
        PtcLambdaQueryWrapper<User> wrapper = new PtcLambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        if (excludedId != null) {
            wrapper.ne(User::getId, excludedId);
        }
        if (userDAO.selectCount(wrapper) > 0) {
            throw BizException.localized("admin.user.duplicateUsername", "用户名已存在");
        }
    }

    /**
     * 校验目标用户存在且属于指定组织。
     */
    private void requireOrganizationUser(Long userId, Long orgId) {
        User user = userDAO.selectById(userId);
        if (user == null || orgId == null || !Objects.equals(user.getOrgId(), orgId)) {
            throw BizException.localized("admin.user.notFoundInOrganization", "用户不存在或不属于当前组织");
        }
    }

}
