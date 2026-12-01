package com.plasticene.admin.system.dept.model.param;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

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
public class DeptParam {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "部门名称")
    private String name;
    @Schema(description = "父级部门id")
    private Long parentId;
    @Schema(description = "状态 0：关闭  1：启用")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "部门负责人用户 ID，更新时传 null 清空，省略时保留原值")
    private Long leader;
    @JsonIgnore
    @Schema(hidden = true)
    private boolean leaderSpecified;

    /** 记录请求是否显式提交负责人字段。 */
    @JsonSetter("leader")
    public void setLeader(Long leader) {
        this.leader = leader;
        this.leaderSpecified = true;
    }
}
