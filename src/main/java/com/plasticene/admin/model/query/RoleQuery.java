package com.plasticene.admin.model.query;

import com.plasticene.boot.common.pojo.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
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
@EqualsAndHashCode(callSuper = true)
@Schema(description = "角色")
public class RoleQuery extends PageQuery {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "公司id")
    private Long orgId;
    @Schema(description = "角色名称")
    private String name;
    @Schema(description = "备注")
    private String remark;
}