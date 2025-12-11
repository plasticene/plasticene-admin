package com.plasticene.admin.controller;

import com.plasticene.admin.service.RoleMenuService;
import com.plasticene.admin.model.param.RoleMenuParam;
import com.plasticene.admin.model.query.RoleMenuQuery;
import com.plasticene.admin.model.vo.RoleMenuVO;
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
 * 角色菜单
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-11
 */
@RestController
@RequestMapping("/roleMenu")
@Tag(name = "角色菜单")
public class RoleMenuController {

    @Resource
    private RoleMenuService roleMenuService;

    @PostMapping
    @Operation(summary = "创建角色菜单")
    public ResponseVO<Long> create(@RequestBody @Validated RoleMenuParam param) {
        Long id = roleMenuService.create(param);
        return ResponseVO.success(id);
    }

    @PutMapping
    @Operation(summary = "修改角色菜单")
    public ResponseVO<Void> update(@RequestBody @Validated RoleMenuParam param) {
        roleMenuService.update(param);
        return ResponseVO.success();
    }

    @DeleteMapping
    @Operation(summary = "批量删除角色菜单")
    public ResponseVO<Void> delete(@RequestBody List<Long> idList) {
        roleMenuService.delete(idList);
        return ResponseVO.success();
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询角色菜单")
    public ResponseVO<PageResult<RoleMenuVO>> page(@Validated RoleMenuQuery query) {
        PageResult<RoleMenuVO> pageResult = roleMenuService.page(query);
        return ResponseVO.success(pageResult);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取角色菜单详情")
    public ResponseVO<RoleMenuVO> detail(@PathVariable("id") Long id) {
        RoleMenuVO vo = roleMenuService.detail(id);
        return ResponseVO.success(vo);
    }
}