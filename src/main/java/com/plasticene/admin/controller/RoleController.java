package com.plasticene.admin.controller;

import com.plasticene.admin.service.RoleService;
import com.plasticene.admin.model.param.RoleParam;
import com.plasticene.admin.model.query.RoleQuery;
import com.plasticene.admin.model.vo.RoleVO;
import com.plasticene.boot.common.pojo.PageResult;
import com.plasticene.boot.common.pojo.ResponseVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;


/**
 * <p>
 * 角色
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-11
 */
@RestController
@RequestMapping("/role")
@Tag(name = "角色")
public class RoleController {

    @Resource
    private RoleService roleService;

    @PostMapping
    @Operation(summary = "创建角色")
    public ResponseVO<Long> create(@RequestBody @Validated RoleParam param) {
        Long id = roleService.create(param);
        return ResponseVO.success(id);
    }

    @PutMapping
    @Operation(summary = "修改角色")
    public ResponseVO<Void> update(@RequestBody @Validated RoleParam param) {
        roleService.update(param);
        return ResponseVO.success();
    }

    @DeleteMapping
    @Operation(summary = "批量删除角色")
    public ResponseVO<Void> delete(@RequestBody List<Long> idList) {
        roleService.delete(idList);
        return ResponseVO.success();
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询角色")
    public ResponseVO<PageResult<RoleVO>> page(@Validated RoleQuery query) {
        PageResult<RoleVO> pageResult = roleService.page(query);
        return ResponseVO.success(pageResult);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取角色详情")
    public ResponseVO<RoleVO> detail(@PathVariable("id") Long id) {
        RoleVO vo = roleService.detail(id);
        return ResponseVO.success(vo);
    }
}