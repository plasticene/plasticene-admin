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
    @NotNull(message = "用户ID不能为空")
    @Positive(message = "用户ID必须为正数")
    private Long id;

    @Schema(description = "密码", accessMode = Schema.AccessMode.WRITE_ONLY)
    @NotBlank(message = "密码不能为空")
    @Size(min = 8, max = 32, message = "密码长度必须为8～32位")
    @Pattern(regexp = "(?=.*[A-Za-z])(?=.*[0-9])[^\\s\\p{Z}]{8,32}",
            message = "密码须为8～32位，包含字母和数字，且不能包含空白字符")
    @ToString.Exclude
    private String password;
}
