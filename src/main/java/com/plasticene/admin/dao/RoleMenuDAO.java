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

    List<MenuVO> listMenuByRoleIds(List<Long> roleIds);

}
