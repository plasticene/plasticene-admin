package com.plasticene.admin.system.role.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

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
public class RoleVO {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "公司id")
    private Long orgId;
    @Schema(description = "角色名称")
    private String name;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "状态 0:关闭  1：启用")
    private Integer status;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
    @Schema(description = "菜单id")
    private List<Long> menuIds;
}
