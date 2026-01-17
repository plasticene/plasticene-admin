package com.plasticene.admin.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

/**
* <p>
* 部门
* </p>
*
* @author ZFJ
* @since 2026-01-09
*/
@Data
@Schema(description = "部门")
public class DeptDTO {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "公司id")
    private Long orgId;
    @Schema(description = "部门名称")
    private String name;
    @Schema(description = "父级部门id")
    private Long parentId;
    @Schema(description = "状态 0：关闭  1：启用")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
}