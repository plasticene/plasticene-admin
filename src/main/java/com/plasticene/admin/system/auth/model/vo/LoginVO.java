package com.plasticene.admin.system.auth.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author ZFJ
 * @since 2025/12/10
 */
@Data
@Schema(description = "登录返回信息")
public class LoginVO {
    @Schema(description = "用户id")
    private Long id;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "登录token")
    private String accessToken;
}
