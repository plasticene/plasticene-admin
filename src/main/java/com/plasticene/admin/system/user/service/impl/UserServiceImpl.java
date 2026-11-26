
package com.plasticene.admin.system.user.service.impl;

import com.plasticene.admin.system.user.dao.UserRoleDAO;
import com.plasticene.admin.system.user.entity.User;
import com.plasticene.admin.system.user.dao.UserDAO;
import com.plasticene.admin.system.role.model.vo.RoleVO;
import com.plasticene.admin.system.dept.service.DeptService;
import com.plasticene.admin.system.role.service.RoleService;
import com.plasticene.admin.system.user.service.UserRoleService;
import com.plasticene.admin.system.user.service.UserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plasticene.admin.system.user.model.param.UserParam;
import com.plasticene.admin.system.user.model.query.UserQuery;
import com.plasticene.admin.system.user.model.vo.UserVO;
import cn.hutool.core.collection.CollUtil;
import com.plasticene.boot.common.user.LoginUser;
import com.plasticene.boot.common.user.LoginUserHolder;
import com.plasticene.boot.common.utils.PtcBeanUtils;
import com.plasticene.boot.mybatis.core.query.PtcLambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.plasticene.boot.common.pojo.PageResult;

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

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long create(UserParam param) {
        User user = PtcBeanUtils.copy(param, User.class);
        user.setOrgId(LoginUserHolder.get().getOrgId());
        userDAO.insert(user);
        return user.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(UserParam param) {
        User user = PtcBeanUtils.copy(param, User.class);
        userDAO.updateById(user);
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

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void resetPassword(Long userId, String password) {
        User user = new User();
        user.setId(userId);
        user.setPassword(password);
        userDAO.updateById(user);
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


}
