package com.plasticene.admin.system.auth.service;

import com.plasticene.admin.system.auth.model.vo.LoginVO;

/**
 * 认证服务
 * @author ZFJ
 * @since 2025/12/10
 */
public interface AuthService {

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录信息
     */
    LoginVO login(String username, String password);

    /**
     * 登出
     */
    void logout();



}
