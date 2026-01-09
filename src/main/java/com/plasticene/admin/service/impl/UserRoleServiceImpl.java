
package com.plasticene.admin.service.impl;

import com.plasticene.admin.entity.UserRole;
import com.plasticene.admin.dao.UserRoleDAO;
import com.plasticene.admin.model.vo.RoleVO;
import com.plasticene.admin.service.UserRoleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plasticene.admin.model.param.UserRoleParam;
import com.plasticene.admin.model.query.UserRoleQuery;
import com.plasticene.admin.model.vo.UserRoleVO;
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

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long create(UserRoleParam param) {
        UserRole userRole = PtcBeanUtils.copy(param, UserRole.class);
        userRoleDAO.insert(userRole);
        return userRole.getId();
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


}

