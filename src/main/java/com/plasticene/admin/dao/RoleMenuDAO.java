package com.plasticene.admin.dao;

import com.plasticene.admin.entity.RoleMenu;
import com.plasticene.admin.model.vo.MenuVO;
import com.plasticene.boot.mybatis.core.mapper.BaseMapperX;

import java.util.List;

/**
 * <p>
 * 角色菜单
 *
 * @author ZFJ
 * @since 2025-12-11
 */
public interface RoleMenuDAO extends BaseMapperX<RoleMenu> {

    /**
     * 根据角色id查询菜单
     * @param roleIds 角色id
     * @return 菜单
     */
    List<MenuVO> listMenuByRoleIds(List<Long> roleIds);

    /**
     * 根据角色id查询菜单id
     * @param roleId 角色id
     * @return 菜单id
     */
    List<Long> listMenuIdsByRoleId(Long roleId);

}
