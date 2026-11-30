
package com.plasticene.admin.system.menu.service.impl;

import com.plasticene.admin.system.menu.entity.Menu;
import com.plasticene.admin.system.menu.dao.MenuDAO;
import com.plasticene.admin.system.menu.service.MenuService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plasticene.admin.system.menu.model.param.MenuParam;
import com.plasticene.admin.system.menu.model.query.MenuQuery;
import com.plasticene.admin.system.menu.model.vo.MenuVO;
import cn.hutool.core.collection.CollUtil;
import com.plasticene.boot.common.constant.CommonConstant;
import com.plasticene.boot.common.utils.PtcBeanUtils;
import com.plasticene.boot.common.utils.TreeUtils;
import com.plasticene.boot.mybatis.core.query.PtcLambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.plasticene.boot.common.pojo.PageResult;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 菜单
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-11
 */
@Service
public class MenuServiceImpl extends ServiceImpl<MenuDAO, Menu> implements MenuService {
    @Resource
    private MenuDAO menuDAO;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long create(MenuParam param) {
        Menu menu = toMenu(param);
        menuDAO.insert(menu);
        return menu.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(MenuParam param) {
        Menu menu = toMenu(param);
        menuDAO.updateById(menu);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Long> idList) {
        if (CollUtil.isEmpty(idList)) {
            return;
        }
        menuDAO.deleteByIds(idList);
    }

    @Override
    public PageResult<MenuVO> page(MenuQuery query) {
        PtcLambdaQueryWrapper<Menu> queryWrapper = new PtcLambdaQueryWrapper<>();
        PageResult<Menu> result = menuDAO.selectPage(query, queryWrapper);
        List<MenuVO> voList = PtcBeanUtils.copyList(result.getList(), MenuVO.class);
        return new PageResult<>(voList, result.getTotal(), result.getPages());
    }

    @Override
    public MenuVO detail(Long id) {
        Menu menu = menuDAO.selectById(id);
        return PtcBeanUtils.copy(menu, MenuVO.class);
    }

    @Override
    public List<MenuVO> tree() {
        PtcLambdaQueryWrapper<Menu> queryWrapper = new PtcLambdaQueryWrapper<>();
        queryWrapper.eq(Menu::getStatus, CommonConstant.IS_ON);
        queryWrapper.orderByAsc(Menu::getSeq).orderByDesc(Menu::getId);
        List<Menu> menus = this.list(queryWrapper);
        List<MenuVO> voList = PtcBeanUtils.copyList(menus, MenuVO.class);
        return TreeUtils.listToTree(voList,
                m -> m.getParentId() == 0L,
                (parent, child) -> Objects.equals(parent.getId(), child.getParentId()),
                MenuVO::setChildren);
    }

    private Menu toMenu(MenuParam param) {
        Menu menu = PtcBeanUtils.copy(param, Menu.class);
        if (param.getNameEn() != null) {
            menu.setNameEn(param.getNameEn().strip());
        }
        return menu;
    }
}
