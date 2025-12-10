package com.plasticene.admin.controller;

import com.plasticene.admin.model.param.LoginParam;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author ZFJ
 * @since 2025/12/10
 */
@Tag(name = "认证管理")
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Operation(summary = "用户登录")
    @RequestMapping("/login")
    public void login(@RequestBody @Validated LoginParam param) {

    }
}
