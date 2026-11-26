package com.plasticene.admin.system.auth.controller;

import com.plasticene.admin.system.auth.model.param.LoginParam;
import com.plasticene.admin.system.auth.model.vo.LoginVO;
import com.plasticene.admin.system.auth.service.AuthService;
import com.plasticene.boot.common.pojo.ResponseVO;
import com.plasticene.boot.web.core.anno.ApiLogIgnore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ZFJ
 * @since 2025/12/10
 */
@Tag(name = "认证管理")
@RestController
@RequestMapping("/auth")
@ApiLogIgnore
public class AuthController {
    @Resource
    private AuthService authService;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public ResponseVO<LoginVO> login(@RequestBody @Validated LoginParam param) {
        LoginVO vo = authService.login(param.getUsername(), param.getPassword());
        return ResponseVO.success(vo);
    }

    @Operation(summary = "用户登出")
    @PostMapping("/logout")
    public ResponseVO<Void> logout() {
        authService.logout();
        return ResponseVO.success();
    }

    @Operation(summary = "获取权限码")
    @GetMapping("/codes")
    public ResponseVO<List<String>> getAccessCode() {
        return ResponseVO.success(new ArrayList<>());
    }
}
