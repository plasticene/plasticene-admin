package com.plasticene.admin.system.role.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

/**
* <p>
* 角色
* </p>
*
* @author ZFJ
* @since 2025-12-11
*/
@Data
@Schema(description = "角色")
public class RoleDTO {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "公司id")
    private Long orgId;
    @Schema(description = "角色名称")
    private String name;
    @Schema(description = "备注")
    private String remark;
}
