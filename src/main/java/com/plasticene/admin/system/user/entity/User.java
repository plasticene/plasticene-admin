package com.plasticene.admin.system.user.entity;

import lombok.EqualsAndHashCode;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.plasticene.boot.mybatis.core.metadata.BaseDO;
import lombok.Data;


/**
 * <p>
 * 用户
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-10
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("user")
public class User extends BaseDO {

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 公司id
     */
    @TableField("org_id")
    private Long orgId;

    /**
     * 用户名
     */
    @TableField("username")
    private String username;

    /**
     * 密码
     */
    @TableField("password")
    private String password;

    /**
     * 昵称
     */
    @TableField("nickname")
    private String nickname;

    /**
     * 手机号
     */
    @TableField("mobile")
    private String mobile;

    /**
     * 邮箱
     */
    @TableField("email")
    private String email;

    /**
     * 性别 0：男  1：女
     */
    @TableField("gender")
    private Integer gender;

    /**
     * 状态  0：禁用  1：启用
     */
    @TableField("status")
    private Integer status;

    /**
     * 部门id
     */
    @TableField("dept_id")
    private Long deptId;

    /**
     * 直属上级用户 ID
     */
    @TableField("leader")
    private Long leader;

    /**
     * 团队id
     */
    @TableField("team_id")
    private Long teamId;

    /**
     * 是否是管理员 0：否  1：是
     */
    @TableField("is_admin")
    private Integer isAdmin;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
