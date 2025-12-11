package com.plasticene.admin.controller;

import com.plasticene.admin.service.MenuService;
import com.plasticene.admin.model.param.MenuParam;
import com.plasticene.admin.model.query.MenuQuery;
import com.plasticene.admin.model.vo.MenuVO;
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
 * 菜单
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-11
 */
@RestController
@RequestMapping("/menu")
@Tag(name = "菜单")
public class MenuController {

    @Resource
    private MenuService menuService;

    @PostMapping
    @Operation(summary = "创建菜单")
    public ResponseVO<Long> create(@RequestBody @Validated MenuParam param) {
        Long id = menuService.create(param);
        return ResponseVO.success(id);
    }

    @PutMapping
    @Operation(summary = "修改菜单")
    public ResponseVO<Void> update(@RequestBody @Validated MenuParam param) {
        menuService.update(param);
        return ResponseVO.success();
    }

    @DeleteMapping
    @Operation(summary = "批量删除菜单")
    public ResponseVO<Void> delete(@RequestBody List<Long> idList) {
        menuService.delete(idList);
        return ResponseVO.success();
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询菜单")
    public ResponseVO<PageResult<MenuVO>> page(@Validated MenuQuery query) {
        PageResult<MenuVO> pageResult = menuService.page(query);
        return ResponseVO.success(pageResult);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取菜单详情")
    public ResponseVO<MenuVO> detail(@PathVariable("id") Long id) {
        MenuVO vo = menuService.detail(id);
        return ResponseVO.success(vo);
    }
}