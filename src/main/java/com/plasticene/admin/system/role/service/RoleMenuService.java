package com.plasticene.admin.system.role.service;

import com.plasticene.admin.system.role.entity.RoleMenu;
import com.baomidou.mybatisplus.extension.service.IService;
import com.plasticene.admin.system.role.model.param.RoleMenuParam;
import com.plasticene.admin.system.role.model.query.RoleMenuQuery;
import com.plasticene.admin.system.role.model.vo.RoleMenuVO;
import com.plasticene.boot.common.pojo.PageResult;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 角色菜单
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-11
 */
public interface RoleMenuService extends IService<RoleMenu> {

    /**
     * 创建角色菜单
     * @param param 角色菜单参数
     */
    void create(RoleMenuParam param);

    /**
     * 更新角色菜单
     * @param param 角色菜单参数
     */
    void update(RoleMenuParam param);

    /**
     * 批量删除角色菜单
     * @param idList 角色菜单id集合参数
     */
    void delete(List<Long> idList);

    /**
     * 分页查询角色菜单
     * @param query 查询参数
     * @return pageResult
     */
    PageResult<RoleMenuVO> page(RoleMenuQuery query);

    /**
     * 查询角色菜单
     * @param id 角色菜单id
     * @return RoleMenuVO
     */
    RoleMenuVO detail(Long id);


    /**
     * 根据角色id查询菜单id
     * @param roleId 角色id
     * @return 菜单id集合
     */
    List<Long> listMenuIdByRoleId(Long roleId);


    /**
     * 获取角色菜单map
     * @param roleIds 角色id集合
     * @return 角色菜单map
     */
    Map<Long, List<Long>> getRoleMenuMap(List<Long> roleIds);



}
