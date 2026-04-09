package com.plasticene.admin.controller;

import com.plasticene.admin.service.DeptService;
import com.plasticene.admin.model.param.DeptParam;
import com.plasticene.admin.model.query.DeptQuery;
import com.plasticene.admin.model.vo.DeptVO;
import com.plasticene.boot.common.pojo.PageResult;
import com.plasticene.boot.common.pojo.ResponseVO;
import com.plasticene.boot.web.core.anno.ApiLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;


/**
 * <p>
 * 部门
 * </p>
 *
 * @author ZFJ
 * @since 2026-01-09
 */
@RestController
@RequestMapping("/dept")
@Tag(name = "部门管理")
@ApiLog
public class DeptController {

    @Resource
    private DeptService deptService;

    @Operation(summary = "创建部门")
    @PostMapping
    public ResponseVO<Long> create(@RequestBody @Validated DeptParam param) {
        Long id = deptService.create(param);
        return ResponseVO.success(id);
    }

    @Operation(summary = "修改部门")
    @PutMapping
    public ResponseVO<Void> update(@RequestBody @Validated DeptParam param) {
        deptService.update(param);
        return ResponseVO.success();
    }

    @Operation(summary = "批量删除部门")
    @DeleteMapping
    public ResponseVO<Void> delete(@RequestBody List<Long> idList) {
        deptService.delete(idList);
        return ResponseVO.success();
    }

    @Operation(summary = "分页查询部门")
    @GetMapping("/page")
    public ResponseVO<PageResult<DeptVO>> page(@Validated DeptQuery query) {
        PageResult<DeptVO> pageResult = deptService.page(query);
        return ResponseVO.success(pageResult);
    }

    @Operation(summary = "获取部门详情")
    @GetMapping("/{id}")
    public ResponseVO<DeptVO> detail(@PathVariable("id") Long id) {
        DeptVO vo = deptService.detail(id);
        return ResponseVO.success(vo);
    }

    @Operation(summary = "获取部门列表")
    @GetMapping("/list")
    public ResponseVO<List<DeptVO>> list(@RequestParam(value = "status", required = false) Integer status) {
        List<DeptVO> list = deptService.list(status);
        return ResponseVO.success(list);
    }
}