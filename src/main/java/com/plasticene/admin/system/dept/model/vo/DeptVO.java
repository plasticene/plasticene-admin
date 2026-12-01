package com.plasticene.admin.system.dept.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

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
public class DeptVO {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "公司id")
    private Long orgId;
    @Schema(description = "部门名称")
    private String name;
    @Schema(description = "父级部门id")
    private Long parentId;
    @Schema(description = "部门负责人用户 ID")
    private Long leader;
    @Schema(description = "部门负责人昵称")
    private String leaderName;
    @Schema(description = "状态 0：关闭  1：启用")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "子级部门")
    private List<DeptVO> children;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
