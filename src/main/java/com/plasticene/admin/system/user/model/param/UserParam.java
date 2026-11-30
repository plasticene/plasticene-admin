package com.plasticene.admin.system.user.model.param;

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
    @NotBlank(message = "用户名不能为空")
    @Size(min = 6, max = 32, message = "用户名长度必须为6～32位")
    @Pattern(regexp = "[A-Za-z][A-Za-z0-9_]*", message = "用户名须以字母开头，仅允许字母、数字、下划线")
    private String username;
    @Schema(description = "昵称")
    @NotBlank(message = "昵称不能为空")
    @Size(max = 32, message = "昵称不能超过32个字符")
    private String nickname;
    @Schema(description = "手机号")
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "1[3-9][0-9]{9}", message = "请输入有效的中国大陆11位手机号")
    private String mobile;
    @Schema(description = "邮箱")
    @NotBlank(message = "邮箱不能为空")
    @Size(max = 50, message = "邮箱不能超过50个字符")
    @Email(message = "请输入有效的邮箱地址")
    @Pattern(regexp = "[A-Za-z0-9_'+-]+(?:\\.[A-Za-z0-9_'+-]+)*@(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}", message = "请输入有效的邮箱地址")
    private String email;
    @Schema(description = "性别 0：男  1：女")
    private Integer gender;
    @Schema(description = "状态  0：禁用  1：启用")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "部门id")
    private Long deptId;
}
