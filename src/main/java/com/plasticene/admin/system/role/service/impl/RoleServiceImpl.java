
package com.plasticene.admin.system.role.service.impl;

import com.plasticene.admin.system.role.entity.Role;
import com.plasticene.admin.system.role.dao.RoleDAO;
import com.plasticene.admin.system.role.service.RoleMenuService;
import com.plasticene.admin.system.role.service.RoleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plasticene.admin.system.role.model.param.RoleParam;
import com.plasticene.admin.system.role.model.query.RoleQuery;
import com.plasticene.admin.system.role.model.vo.RoleVO;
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
import java.util.stream.Collectors;

/**
 * <p>
 * 角色
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-11
 */
@Service
public class RoleServiceImpl extends ServiceImpl<RoleDAO, Role> implements RoleService {
    @Resource
    private RoleDAO roleDAO;
    @Resource
    private RoleMenuService roleMenuService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long create(RoleParam param) {
        Role role = PtcBeanUtils.copy(param, Role.class);
        role.setOrgId(LoginUserHolder.get().getOrgId());
        roleDAO.insert(role);
        return role.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(RoleParam param) {
        Role role = PtcBeanUtils.copy(param, Role.class);
        roleDAO.updateById(role);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Long> idList) {
        if (CollUtil.isEmpty(idList)) {
            return;
        }
        roleDAO.deleteByIds(idList);
    }

    @Override
    public PageResult<RoleVO> page(RoleQuery query) {
        PtcLambdaQueryWrapper<Role> queryWrapper = new PtcLambdaQueryWrapper<>();
        queryWrapper.likeIfPresent(Role::getName, query.getName());
        queryWrapper.eqIfPresent(Role::getStatus, query.getStatus());
        queryWrapper.orderByDesc(Role::getId);
        PageResult<Role> result = roleDAO.selectPage(query, queryWrapper);
        List<RoleVO> voList = PtcBeanUtils.copyList(result.getList(), RoleVO.class);
        List<Long> roleIds = voList.stream().map(RoleVO::getId).toList();
        Map<Long, List<Long>> roleMenuMap = roleMenuService.getRoleMenuMap(roleIds);
        voList.forEach(vo -> vo.setMenuIds(roleMenuMap.get(vo.getId())));
        return new PageResult<>(voList, result.getTotal(), result.getPages());
    }

    @Override
    public RoleVO detail(Long id) {
        Role role = roleDAO.selectById(id);
        return PtcBeanUtils.copy(role, RoleVO.class);
    }

    @Override
    public List<RoleVO> list(Integer status) {
        LoginUser loginUser = LoginUserHolder.get();
        PtcLambdaQueryWrapper<Role> queryWrapper = new PtcLambdaQueryWrapper<>();
        queryWrapper.eq(Role::getOrgId, loginUser.getOrgId()).eqIfPresent(Role::getStatus, status);
        queryWrapper.orderByDesc(Role::getId);
        List<Role> roleList = roleDAO.selectList(queryWrapper);
        return PtcBeanUtils.copyList(roleList, RoleVO.class);
    }

    @Override
    public Map<Long, String> getRoleNameMap() {
        PtcLambdaQueryWrapper<Role> queryWrapper = new PtcLambdaQueryWrapper<>();
        queryWrapper.eq(Role::getOrgId, LoginUserHolder.get().getOrgId());
        queryWrapper.select(Role::getId, Role::getName);
        List<Role> roleList = roleDAO.selectList(queryWrapper);
        return roleList.stream().collect(Collectors.toMap(Role::getId, Role::getName));
    }


}
