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
    @NotBlank(message = "用户名不能为空")
    @Size(min = 4, max = 16, message = "用户名长度在4-16位")
    private String username;
    @Schema(description = "密码")
    @NotBlank(message = "密码不能为空")
    @Size(min = 4, max = 16, message = "密码长度在4-16位")
    private String password;
}
