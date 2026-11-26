package com.plasticene.admin.system.dept.service;

import com.plasticene.admin.system.dept.entity.Dept;
import com.baomidou.mybatisplus.extension.service.IService;
import com.plasticene.admin.system.dept.model.param.DeptParam;
import com.plasticene.admin.system.dept.model.query.DeptQuery;
import com.plasticene.admin.system.dept.model.vo.DeptVO;
import com.plasticene.boot.common.pojo.PageResult;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 部门
 * </p>
 *
 * @author ZFJ
 * @since 2026-01-09
 */
public interface DeptService extends IService<Dept> {

    /**
     * 创建部门
     * @param param 部门参数
     * @return id
     */
    Long create(DeptParam param);

    /**
     * 更新部门
     * @param param 部门参数
     */
    void update(DeptParam param);

    /**
     * 批量删除部门
     * @param idList 部门id集合参数
     */
    void delete(List<Long> idList);

    /**
     * 分页查询部门
     * @param query 查询参数
     * @return pageResult
     */
    PageResult<DeptVO> page(DeptQuery query);

    /**
     * 查询部门
     * @param id 部门id
     * @return DeptVO
     */
    DeptVO detail(Long id);


    /**
     * 查询部门树
     * @param status 状态 0-禁用 1-正常
     * @return 部门树
     */
    List<DeptVO> tree(Integer status);

    /**
     * 获取部门名称map
     * @return 部门名称map
     */
    Map<Long, String> getDeptNameMap();



}
