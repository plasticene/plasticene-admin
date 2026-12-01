package com.plasticene.admin.system.role.model.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
* <p>
* 角色菜单
* </p>
*
* @author ZFJ
* @since 2025-12-11
*/
@Data
@Schema(description = "角色菜单")
public class RoleMenuParam {
    @Schema(description = "角色id")
    @NotNull(message = "{admin.validation.roleIdRequired}")
    private Long roleId;
    @Schema(description = "菜单id")
    @NotEmpty(message = "{admin.validation.menuIdRequired}")
    private List<Long> menuIds;
}
