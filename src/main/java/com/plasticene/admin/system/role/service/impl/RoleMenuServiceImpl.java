
package com.plasticene.admin.system.role.service.impl;

import com.plasticene.admin.system.role.entity.RoleMenu;
import com.plasticene.admin.system.role.dao.RoleMenuDAO;
import com.plasticene.admin.system.role.service.RoleMenuService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plasticene.admin.system.role.model.param.RoleMenuParam;
import com.plasticene.admin.system.role.model.query.RoleMenuQuery;
import com.plasticene.admin.system.role.model.vo.RoleMenuVO;
import cn.hutool.core.collection.CollUtil;
import com.plasticene.boot.common.user.LoginUserHolder;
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
 * 角色菜单
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-11
 */
@Service
public class RoleMenuServiceImpl extends ServiceImpl<RoleMenuDAO, RoleMenu> implements RoleMenuService {
    @Resource
    private RoleMenuDAO roleMenuDAO;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void create(RoleMenuParam param) {
        Long roleId = param.getRoleId();
        List<Long> menuIds = param.getMenuIds();
        Long orgId = LoginUserHolder.get().getOrgId();
        PtcLambdaQueryWrapper<RoleMenu> queryWrapper = new PtcLambdaQueryWrapper<>();
        queryWrapper.eq(RoleMenu::getRoleId, param.getRoleId());
        roleMenuDAO.delete(queryWrapper);
        List<RoleMenu> roleMenus = new ArrayList<>();
        menuIds.forEach(menuId -> {
            RoleMenu roleMenu = new RoleMenu();
            roleMenu.setRoleId(roleId);
            roleMenu.setMenuId(menuId);
            roleMenu.setOrgId(orgId);
            roleMenus.add(roleMenu);
        });
        roleMenuDAO.insert(roleMenus);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(RoleMenuParam param) {
        RoleMenu roleMenu = PtcBeanUtils.copy(param, RoleMenu.class);
        roleMenuDAO.updateById(roleMenu);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Long> idList) {
        if (CollUtil.isEmpty(idList)) {
            return;
        }
        roleMenuDAO.deleteByIds(idList);
    }

    @Override
    public PageResult<RoleMenuVO> page(RoleMenuQuery query) {
        PtcLambdaQueryWrapper<RoleMenu> queryWrapper = new PtcLambdaQueryWrapper<>();
        PageResult<RoleMenu> result = roleMenuDAO.selectPage(query, queryWrapper);
        List<RoleMenuVO> voList = PtcBeanUtils.copyList(result.getList(), RoleMenuVO.class);
        return new PageResult<>(voList, result.getTotal(), result.getPages());
    }

    @Override
    public RoleMenuVO detail(Long id) {
        RoleMenu roleMenu = roleMenuDAO.selectById(id);
        return PtcBeanUtils.copy(roleMenu, RoleMenuVO.class);
    }

    @Override
    public List<Long> listMenuIdByRoleId(Long roleId) {
        return roleMenuDAO.listMenuIdsByRoleId(roleId);
    }

    @Override
    public Map<Long, List<Long>> getRoleMenuMap(List<Long> roleIds) {
        if (CollUtil.isEmpty(roleIds)) {
            return Map.of();
        }
        PtcLambdaQueryWrapper<RoleMenu> queryWrapper = new PtcLambdaQueryWrapper<>();
        queryWrapper.in(RoleMenu::getRoleId, roleIds);
        List<RoleMenu> roleMenus = roleMenuDAO.selectList(queryWrapper);
        return roleMenus.stream().collect(Collectors.groupingBy(RoleMenu::getRoleId,
                Collectors.mapping(RoleMenu::getMenuId, Collectors.toList())));

    }


}
