package com.plasticene.admin.model.param;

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
public class RoleParam {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "角色名称")
    private String name;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "状态 0:关闭  1：启用")
    private Integer status;
}
