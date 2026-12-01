package com.plasticene.admin.system.auth.model.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * @author ZFJ
 * @since 2025/12/10
 */
@Data
@Schema(description = "登录参数")
public class LoginParam {
    @Schema(description = "用户名")
    @NotBlank(message = "{admin.validation.usernameRequired}")
    @Size(min = 4, max = 16, message = "{admin.validation.loginUsernameLength}")
    private String username;
    @Schema(description = "密码")
    @NotBlank(message = "{admin.validation.passwordRequired}")
    @Size(min = 4, max = 16, message = "{admin.validation.loginPasswordLength}")
    private String password;
}
