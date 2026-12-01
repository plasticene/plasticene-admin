package com.plasticene.admin.system.user.model.param;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
* <p>
* 用户
* </p>
*
* @author ZFJ
* @since 2025-12-10
*/
@Data
@Schema(description = "用户")
public class UserParam {
    @Schema(description = "用户名")
    @NotBlank(message = "{admin.validation.usernameRequired}")
    @Size(min = 6, max = 32, message = "{admin.validation.usernameLength}")
    @Pattern(regexp = "[A-Za-z][A-Za-z0-9_]*", message = "{admin.validation.usernameFormat}")
    private String username;
    @Schema(description = "昵称")
    @NotBlank(message = "{admin.validation.nicknameRequired}")
    @Size(max = 32, message = "{admin.validation.nicknameLength}")
    private String nickname;
    @Schema(description = "手机号")
    @NotBlank(message = "{admin.validation.phoneRequired}")
    @Pattern(regexp = "1[3-9][0-9]{9}", message = "{admin.validation.phoneFormat}")
    private String mobile;
    @Schema(description = "邮箱")
    @NotBlank(message = "{admin.validation.emailRequired}")
    @Size(max = 50, message = "{admin.validation.emailLength}")
    @Email(message = "{admin.validation.emailFormat}")
    @Pattern(regexp = "[A-Za-z0-9_'+-]+(?:\\.[A-Za-z0-9_'+-]+)*@(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}", message = "{admin.validation.emailFormat}")
    private String email;
    @Schema(description = "性别 0：男  1：女")
    private Integer gender;
    @Schema(description = "状态  0：禁用  1：启用")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "部门id")
    private Long deptId;
    @Schema(description = "直属上级用户 ID，更新时传 null 清空，省略时保留原值")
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
