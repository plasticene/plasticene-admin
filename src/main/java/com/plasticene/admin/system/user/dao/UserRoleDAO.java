package com.plasticene.admin.system.user.dao;

import com.plasticene.admin.system.user.entity.UserRole;
import com.plasticene.admin.system.role.model.vo.RoleVO;
import com.plasticene.boot.mybatis.core.mapper.BaseMapperX;

import java.util.List;

/**
 * <p>
 * 用户角色
 *
 * @author ZFJ
 * @since 2025-12-11
 */
public interface UserRoleDAO extends BaseMapperX<UserRole> {

    /**
     * 根据用户id查询角色
     * @param userId 用呼id
     * @return 角色列表
     */
    List<RoleVO> listRolesByUserId(Long userId);

    /**
     * 根据用户id查询角色id
     * @param userId 用呼id
     * @return 角色id列表
     */
    List<Long> listRoleIdsByUserId(Long userId);

}
