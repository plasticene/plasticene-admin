package com.plasticene.admin.dao;

import com.plasticene.admin.entity.UserRole;
import com.plasticene.admin.model.vo.RoleVO;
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

    List<RoleVO> listRoleByUserId(Long userId);

    List<Long> listRoleIdByUserId(Long userId);

}
