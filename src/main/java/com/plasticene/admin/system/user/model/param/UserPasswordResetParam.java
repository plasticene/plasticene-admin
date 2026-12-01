package com.plasticene.admin.system.user.model.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

/**
 * 管理员重置用户密码参数。
 *
 * @author ZFJ
 * @since 2026-11-27
 */
@Data
@Schema(description = "管理员重置用户密码参数")
public class UserPasswordResetParam {
    @Schema(description = "用户ID")
    @NotNull(message = "{admin.validation.userIdUppercaseRequired}")
    @Positive(message = "{admin.validation.positiveUserId}")
    private Long id;

    @Schema(description = "密码", accessMode = Schema.AccessMode.WRITE_ONLY)
    @NotBlank(message = "{admin.validation.passwordRequired}")
    @Size(min = 8, max = 32, message = "{admin.validation.passwordLength}")
    @Pattern(regexp = "(?=.*[A-Za-z])(?=.*[0-9])[^\\s\\p{Z}]{8,32}",
            message = "{admin.validation.passwordFormat}")
    @ToString.Exclude
    private String password;
}
