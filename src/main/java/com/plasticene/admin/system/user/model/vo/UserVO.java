package com.plasticene.admin.system.user.model.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.plasticene.admin.system.menu.model.vo.MenuVO;
import com.plasticene.admin.system.role.model.vo.RoleVO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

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
public class UserVO {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "公司id")
    private Long orgId;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "昵称")
    private String nickname;
    @Schema(description = "手机号")
    private String mobile;
    @Schema(description = "邮箱")
    private String email;
    @Schema(description = "性别 0：男  1：女")
    private Integer gender;
    @Schema(description = "状态  0：禁用  1：启用")
    private Integer status;
    @Schema(description = "角色信息")
    private List<RoleVO> roles;
    @Schema(description = "菜单信息")
    private List<MenuVO> menus;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "部门id")
    private Long deptId;
    @Schema(description = "直属上级用户 ID")
    private Long leader;
    @Schema(description = "直属上级昵称")
    private String leaderName;
    @Schema(description = "部门名称")
    private String deptName;
    @Schema(description = "角色id")
    private List<Long> roleIds;
    @Schema(description = "角色名称")
    private List<String> roleNames;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "当前登录账号是否可以管理用户，仅在获取当前用户信息时返回")
    private Boolean canManageUsers;
}
