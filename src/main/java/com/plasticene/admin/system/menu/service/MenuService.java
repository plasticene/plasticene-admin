package com.plasticene.admin.system.menu.service;

import com.plasticene.admin.system.menu.entity.Menu;
import com.baomidou.mybatisplus.extension.service.IService;
import com.plasticene.admin.system.menu.model.param.MenuParam;
import com.plasticene.admin.system.menu.model.query.MenuQuery;
import com.plasticene.admin.system.menu.model.vo.MenuVO;
import com.plasticene.boot.common.pojo.PageResult;
import java.util.List;

/**
 * <p>
 * 菜单
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-11
 */
public interface MenuService extends IService<Menu> {

    /**
     * 创建菜单
     * @param param 菜单参数
     * @return id
     */
    Long create(MenuParam param);

    /**
     * 更新菜单
     * @param param 菜单参数
     */
    void update(MenuParam param);

    /**
     * 批量删除菜单
     * @param idList 菜单id集合参数
     */
    void delete(List<Long> idList);

    /**
     * 分页查询菜单
     * @param query 查询参数
     * @return pageResult
     */
    PageResult<MenuVO> page(MenuQuery query);

    /**
     * 查询菜单
     * @param id 菜单id
     * @return MenuVO
     */
    MenuVO detail(Long id);

    /**
     * 查询菜单树
     * @return 菜单列表
     */
    List<MenuVO> tree();



}
