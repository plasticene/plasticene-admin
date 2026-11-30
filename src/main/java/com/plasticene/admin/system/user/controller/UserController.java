package com.plasticene.admin.system.user.controller;

import com.plasticene.admin.system.user.model.param.UserCreateParam;
import com.plasticene.admin.system.user.model.param.UserPasswordResetParam;
import com.plasticene.admin.system.user.model.param.UserRoleParam;
import com.plasticene.admin.system.user.model.param.UserUpdateParam;
import com.plasticene.admin.system.user.model.query.UserQuery;
import com.plasticene.admin.system.user.model.vo.UserVO;
import com.plasticene.admin.system.user.service.UserRoleService;
import com.plasticene.admin.system.user.service.UserService;
import com.plasticene.boot.common.enums.ResponseCodeEnum;
import com.plasticene.boot.common.pojo.PageResult;
import com.plasticene.boot.common.pojo.ResponseVO;
import com.plasticene.boot.web.core.anno.ApiLogIgnore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;


/**
 * <p>
 * 用户
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-10
 */
@RestController
@RequestMapping("/user")
@Tag(name = "用户")
@ApiLogIgnore
@Slf4j
public class UserController {

    @Resource
    private UserService userService;
    @Resource
    private UserRoleService userRoleService;

    @PostMapping
    @Operation(summary = "创建用户")
    public ResponseVO<Long> create(@RequestBody @Validated UserCreateParam param) {
        Long id = userService.create(param);
        return ResponseVO.success(id);
    }

    @PutMapping
    @Operation(summary = "修改用户")
    public ResponseVO<Void> update(@RequestBody @Validated UserUpdateParam param) {
        userService.update(param);
        return ResponseVO.success();
    }

    @DeleteMapping
    @Operation(summary = "批量删除用户")
    public ResponseVO<Void> delete(@RequestBody List<Long> idList) {
        userService.delete(idList);
        return ResponseVO.success();
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询用户")
    public ResponseVO<PageResult<UserVO>> page(@Validated UserQuery query) {
        PageResult<UserVO> pageResult = userService.page(query);
        log.info("分页查询用户列表成功");
        return ResponseVO.success(pageResult);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取用户详情")
    public ResponseVO<UserVO> detail(@PathVariable("id") Long id) {
        UserVO vo = userService.detail(id);
        return ResponseVO.success(vo);
    }

    @Operation(summary = "获取用户信息")
    @GetMapping("/info")
    public ResponseVO<UserVO> getUserInfo() {
        UserVO vo = userService.getUserInfo();
        return ResponseVO.success(vo);
    }

    @Operation(summary = "分配角色")
    @PostMapping("/role/assign")
    public ResponseVO<Void> assignRole(@RequestBody @Validated UserRoleParam param) {
        userRoleService.create(param);
        return ResponseVO.success();
    }

    @Operation(summary = "重置密码")
    @PostMapping("/password/reset")
    public ResponseVO<Void> resetPassword(@RequestBody @Validated UserPasswordResetParam param) {
        userService.resetPassword(param);
        return ResponseVO.success();
    }

    @Operation(summary = "获取用户列表")
    @GetMapping("/list")
    public ResponseVO<List<UserVO>> list(@RequestParam(value = "status", required = false) Integer status) {
        List<UserVO> voList = userService.list(status);
        return ResponseVO.success(voList);
    }

    /**
     * 返回用户字段校验提示，避免完整异常中的密码原值进入日志或响应。
     * @param exception 参数校验异常
     * @return 仅包含字段名及校验提示的错误响应
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseVO<Map<String, String>> handleValidationException(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        ResponseVO<Map<String, String>> response = ResponseVO.failure(ResponseCodeEnum.BAD_REQUEST, errors);
        response.setMsg(String.join("；", errors.values()));
        return response;
    }

}
