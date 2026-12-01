package com.plasticene.admin.system.user.model.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 修改用户资料参数。
 *
 * @author ZFJ
 * @since 2026-11-27
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "修改用户资料参数")
public class UserUpdateParam extends UserParam {
    @Schema(description = "用户ID")
    @NotNull(message = "{admin.validation.userIdUppercaseRequired}")
    @Positive(message = "{admin.validation.positiveUserId}")
    private Long id;
}
