package com.plasticene.admin.system.user.model.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
* <p>
* 用户角色
* </p>
*
* @author ZFJ
* @since 2025-12-11
*/
@Data
@Schema(description = "用户角色")
public class UserRoleParam {
    @Schema(description = "用户id")
    @NotNull(message = "{admin.validation.userIdRequired}")
    private Long userId;
    @Schema(description = "角色id")
    @NotEmpty(message = "{admin.validation.roleIdRequired}")
    private List<Long> roleIds;
}
