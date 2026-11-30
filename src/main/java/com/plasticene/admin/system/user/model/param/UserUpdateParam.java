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
    @NotNull(message = "用户ID不能为空")
    @Positive(message = "用户ID必须为正数")
    private Long id;
}
