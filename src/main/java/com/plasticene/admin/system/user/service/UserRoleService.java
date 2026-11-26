package com.plasticene.admin.system.user.service;

import com.plasticene.admin.system.user.entity.UserRole;
import com.baomidou.mybatisplus.extension.service.IService;
import com.plasticene.admin.system.user.model.param.UserRoleParam;
import com.plasticene.admin.system.user.model.query.UserRoleQuery;
import com.plasticene.admin.system.role.model.vo.RoleVO;
import com.plasticene.admin.system.user.model.vo.UserRoleVO;
import com.plasticene.boot.common.pojo.PageResult;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 用户角色
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-11
 */
public interface UserRoleService extends IService<UserRole> {

    /**
     * 创建用户角色
     * @param param 用户角色参数
     */
    void create(UserRoleParam param);

    /**
     * 更新用户角色
     * @param param 用户角色参数
     */
    void update(UserRoleParam param);

    /**
     * 批量删除用户角色
     * @param idList 用户角色id集合参数
     */
    void delete(List<Long> idList);

    /**
     * 分页查询用户角色
     * @param query 查询参数
     * @return pageResult
     */
    PageResult<UserRoleVO> page(UserRoleQuery query);

    /**
     * 查询用户角色
     * @param id 用户角色id
     * @return UserRoleVO
     */
    UserRoleVO detail(Long id);

    /**
     * 根据用户id查询角色列表
     * @param userId 用户id
     * @return 角色列表
     */
    List<RoleVO> listRoleByUserId(Long userId);

    /**
     * 根据用户id查询角色id列表
     * @param userId 用户id
     * @return 角色id列表
     */
    List<Long> listRoleIdByUserId(Long userId);


    /**
     * 获取用户角色map
     * @param userIds 用户id列表
     * @return 用户角色map
     */
    Map<Long, List<Long>> getUserRoleMap(List<Long> userIds);





}
