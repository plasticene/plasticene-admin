
package com.plasticene.admin.system.user.service.impl;

import com.plasticene.admin.system.user.entity.UserRole;
import com.plasticene.admin.system.user.dao.UserRoleDAO;
import com.plasticene.admin.system.role.model.vo.RoleVO;
import com.plasticene.admin.system.user.service.UserRoleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plasticene.admin.system.user.model.param.UserRoleParam;
import com.plasticene.admin.system.user.model.query.UserRoleQuery;
import com.plasticene.admin.system.user.model.vo.UserRoleVO;
import cn.hutool.core.collection.CollUtil;
import com.plasticene.boot.common.user.LoginUser;
import com.plasticene.boot.common.utils.PtcBeanUtils;
import com.plasticene.boot.mybatis.core.query.PtcLambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.plasticene.boot.common.pojo.PageResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户角色
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-11
 */
@Service
public class UserRoleServiceImpl extends ServiceImpl<UserRoleDAO, UserRole> implements UserRoleService {
    @Resource
    private UserRoleDAO userRoleDAO;
    @Resource
    private UserManagementAccess userManagementAccess;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void create(UserRoleParam param) {
        LoginUser loginUser = userManagementAccess.requireSuperAdmin();
        Long userId = param.getUserId();
        List<Long> roleIds = param.getRoleIds();
        PtcLambdaQueryWrapper<UserRole> queryWrapper = new PtcLambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getUserId, userId);
        userRoleDAO.delete(queryWrapper);
        List<UserRole> userRoles = new ArrayList<>(roleIds.size());
        roleIds.forEach(roleId -> {
            UserRole userRole = new UserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            userRole.setOrgId(loginUser.getOrgId());
            userRoles.add(userRole);
        });
        userRoleDAO.insert(userRoles);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(UserRoleParam param) {
        UserRole userRole = PtcBeanUtils.copy(param, UserRole.class);
        userRoleDAO.updateById(userRole);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Long> idList) {
        if (CollUtil.isEmpty(idList)) {
            return;
        }
        userRoleDAO.deleteByIds(idList);
    }

    @Override
    public PageResult<UserRoleVO> page(UserRoleQuery query) {
        PtcLambdaQueryWrapper<UserRole> queryWrapper = new PtcLambdaQueryWrapper<>();
        PageResult<UserRole> result = userRoleDAO.selectPage(query, queryWrapper);
        List<UserRoleVO> voList = PtcBeanUtils.copyList(result.getList(), UserRoleVO.class);
        return new PageResult<>(voList, result.getTotal(), result.getPages());
    }

    @Override
    public UserRoleVO detail(Long id) {
        UserRole userRole = userRoleDAO.selectById(id);
        return PtcBeanUtils.copy(userRole, UserRoleVO.class);
    }

    @Override
    public List<RoleVO> listRoleByUserId(Long userId) {
        return userRoleDAO.listRolesByUserId(userId);
    }

    @Override
    public List<Long> listRoleIdByUserId(Long userId) {
        return userRoleDAO.listRoleIdsByUserId(userId);
    }

    @Override
    public Map<Long, List<Long>> getUserRoleMap(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Map.of();
        }
        PtcLambdaQueryWrapper<UserRole> queryWrapper = new PtcLambdaQueryWrapper<>();
        queryWrapper.in(UserRole::getUserId, userIds);
        List<UserRole> userRoles = userRoleDAO.selectList(queryWrapper);
        return userRoles.stream().collect(
                Collectors.groupingBy(UserRole::getUserId,
                        Collectors.mapping(UserRole::getRoleId, Collectors.toList()))
        );
    }


}
