package com.plasticene.admin.controller;

import com.plasticene.admin.service.UserRoleService;
import com.plasticene.admin.model.param.UserRoleParam;
import com.plasticene.admin.model.query.UserRoleQuery;
import com.plasticene.admin.model.vo.UserRoleVO;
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
 * 用户角色
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-11
 */
@RestController
@RequestMapping("/userRole")
@Tag(name = "用户角色")
public class UserRoleController {

    @Resource
    private UserRoleService userRoleService;

    @PostMapping
    @Operation(summary = "创建用户角色")
    public ResponseVO<Long> create(@RequestBody @Validated UserRoleParam param) {
        Long id = userRoleService.create(param);
        return ResponseVO.success(id);
    }

    @PutMapping
    @Operation(summary = "修改用户角色")
    public ResponseVO<Void> update(@RequestBody @Validated UserRoleParam param) {
        userRoleService.update(param);
        return ResponseVO.success();
    }

    @DeleteMapping
    @Operation(summary = "批量删除用户角色")
    public ResponseVO<Void> delete(@RequestBody List<Long> idList) {
        userRoleService.delete(idList);
        return ResponseVO.success();
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询用户角色")
    public ResponseVO<PageResult<UserRoleVO>> page(@Validated UserRoleQuery query) {
        PageResult<UserRoleVO> pageResult = userRoleService.page(query);
        return ResponseVO.success(pageResult);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取用户角色详情")
    public ResponseVO<UserRoleVO> detail(@PathVariable("id") Long id) {
        UserRoleVO vo = userRoleService.detail(id);
        return ResponseVO.success(vo);
    }
}