
package com.plasticene.admin.service.impl;

import com.plasticene.admin.entity.RoleMenu;
import com.plasticene.admin.dao.RoleMenuDAO;
import com.plasticene.admin.service.RoleMenuService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plasticene.admin.model.param.RoleMenuParam;
import com.plasticene.admin.model.query.RoleMenuQuery;
import com.plasticene.admin.model.vo.RoleMenuVO;
import cn.hutool.core.collection.CollUtil;
import com.plasticene.boot.common.utils.PtcBeanUtils;
import com.plasticene.boot.mybatis.core.query.PtcLambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.plasticene.boot.common.pojo.PageResult;
import java.util.List;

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
    public Long create(RoleMenuParam param) {
        RoleMenu roleMenu = PtcBeanUtils.copy(param, RoleMenu.class);
        roleMenuDAO.insert(roleMenu);
        return roleMenu.getId();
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




}

