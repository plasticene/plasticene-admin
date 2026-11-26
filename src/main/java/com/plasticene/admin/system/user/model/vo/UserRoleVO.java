package com.plasticene.admin.system.user.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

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
public class UserRoleVO {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "公司id")
    private Long orgId;
    @Schema(description = "用户id")
    private Long userId;
    @Schema(description = "角色id")
    private Long roleId;
}
