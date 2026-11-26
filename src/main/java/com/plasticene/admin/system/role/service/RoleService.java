package com.plasticene.admin.system.role.service;

import com.plasticene.admin.system.role.entity.Role;
import com.baomidou.mybatisplus.extension.service.IService;
import com.plasticene.admin.system.role.model.param.RoleParam;
import com.plasticene.admin.system.role.model.query.RoleQuery;
import com.plasticene.admin.system.role.model.vo.RoleVO;
import com.plasticene.boot.common.pojo.PageResult;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 角色
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-11
 */
public interface RoleService extends IService<Role> {

    /**
     * 创建角色
     * @param param 角色参数
     * @return id
     */
    Long create(RoleParam param);

    /**
     * 更新角色
     * @param param 角色参数
     */
    void update(RoleParam param);

    /**
     * 批量删除角色
     * @param idList 角色id集合参数
     */
    void delete(List<Long> idList);

    /**
     * 分页查询角色
     * @param query 查询参数
     * @return pageResult
     */
    PageResult<RoleVO> page(RoleQuery query);

    /**
     * 查询角色
     * @param id 角色id
     * @return RoleVO
     */
    RoleVO detail(Long id);


    /**
     * 查询角色列表
     * @param status 角色状态 0-禁用 1-正常
     * @return RoleVO
     */
    List<RoleVO> list(Integer status);


    /**
     * 获取角色名称map
     * @return 角色名称map
     */
    Map<Long, String> getRoleNameMap();



}
