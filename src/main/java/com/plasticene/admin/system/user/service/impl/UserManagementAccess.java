package com.plasticene.admin.system.user.service.impl;

import com.plasticene.admin.system.user.dao.UserDAO;
import com.plasticene.admin.system.user.entity.User;
import com.plasticene.boot.common.enums.ResponseCodeEnum;
import com.plasticene.boot.common.exception.BizException;
import com.plasticene.boot.common.user.LoginUser;
import com.plasticene.boot.common.user.LoginUserHolder;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 校验当前登录账号的用户管理权限。
 *
 * @author ZFJ
 * @since 2026-12-01
 */
@Component
public class UserManagementAccess {

    private final UserDAO userDAO;

    /**
     * @param userDAO 用于查询当前登录账号的持久化权限
     */
    public UserManagementAccess(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    LoginUser requireSuperAdmin() {
        LoginUser loginUser = LoginUserHolder.get();
        if (loginUser == null || loginUser.getId() == null
                || !canManageUsers(loginUser, userDAO.selectById(loginUser.getId()))) {
            throw new BizException(ResponseCodeEnum.FORBIDDEN);
        }
        return loginUser;
    }

    boolean canManageUsers(LoginUser loginUser, User user) {
        return user != null && Objects.equals(user.getIsAdmin(), 1) && loginUser.getOrgId() != null
                && Objects.equals(user.getOrgId(), loginUser.getOrgId());
    }
}
