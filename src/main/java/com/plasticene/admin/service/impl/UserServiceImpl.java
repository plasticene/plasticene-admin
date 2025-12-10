
package com.plasticene.admin.service.impl;

import com.plasticene.admin.entity.User;
import com.plasticene.admin.dao.UserDAO;
import com.plasticene.admin.service.UserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.plasticene.admin.model.param.UserParam;
import com.plasticene.admin.model.query.UserQuery;
import com.plasticene.admin.model.vo.UserVO;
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
 * 用户
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-10
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserDAO, User> implements UserService {
    @Resource
    private UserDAO userDAO;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long create(UserParam param) {
        User user = PtcBeanUtils.copy(param, User.class);
        userDAO.insert(user);
        return user.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(UserParam param) {
        User user = PtcBeanUtils.copy(param, User.class);
        userDAO.updateById(user);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(List<Long> idList) {
        if (CollUtil.isEmpty(idList)) {
            return;
        }
        userDAO.deleteByIds(idList);
    }

    @Override
    public PageResult<UserVO> page(UserQuery query) {
        PtcLambdaQueryWrapper<User> queryWrapper = new PtcLambdaQueryWrapper<>();
        PageResult<User> result = userDAO.selectPage(query, queryWrapper);
        List<UserVO> voList = PtcBeanUtils.copyList(result.getList(), UserVO.class);
        return new PageResult<>(voList, result.getTotal(), result.getPages());
    }

    @Override
    public UserVO detail(Long id) {
        User user = userDAO.selectById(id);
        return PtcBeanUtils.copy(user, UserVO.class);
    }

    @Override
    public User getUserByUsername(String username) {
        PtcLambdaQueryWrapper<User> queryWrapper = new PtcLambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        return userDAO.selectOne(queryWrapper);
    }




}

