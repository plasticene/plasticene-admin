package com.plasticene.admin.model.query;

import com.plasticene.boot.common.pojo.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
* <p>
* 角色菜单
* </p>
*
* @author ZFJ
* @since 2025-12-11
*/
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "角色菜单")
public class RoleMenuQuery extends PageQuery {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "公司id")
    private Long orgId;
    @Schema(description = "角色id")
    private Long roleId;
    @Schema(description = "菜单id")
    private Long menuId;
}