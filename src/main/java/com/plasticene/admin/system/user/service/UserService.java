package com.plasticene.admin.system.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.plasticene.admin.system.user.entity.User;
import com.plasticene.admin.system.user.model.param.UserCreateParam;
import com.plasticene.admin.system.user.model.param.UserPasswordResetParam;
import com.plasticene.admin.system.user.model.param.UserUpdateParam;
import com.plasticene.admin.system.user.model.query.UserQuery;
import com.plasticene.admin.system.user.model.vo.UserVO;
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
public interface UserService extends IService<User> {

    /**
     * 创建用户
     * @param param 用户参数
     * @return id
     */
    Long create(UserCreateParam param);

    /**
     * 更新用户
     * @param param 用户参数
     */
    void update(UserUpdateParam param);

    /**
     * 批量删除用户
     * @param idList 用户id集合参数
     */
    void delete(List<Long> idList);

    /**
     * 分页查询用户
     * @param query 查询参数
     * @return pageResult
     */
    PageResult<UserVO> page(UserQuery query);

    /**
     * 查询用户
     * @param id 用户id
     * @return UserVO
     */
    UserVO detail(Long id);


    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return User
     */
    User getUserByUsername(String username);

    /**
     * 获取登录用户信息
     * @return UserVO
     */
    UserVO getUserInfo();

    /**
     * 重置密码
     * @param param 用户ID及新密码
     */
    void resetPassword(UserPasswordResetParam param);

    /**
     * 获取用户列表(用于下拉框)
     * @param status 状态 0:禁用 1:正常  可以不传即null
     * @return 用户列表
     */
    List<UserVO> list(Integer status);



}
