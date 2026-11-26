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
 * 用户角色
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-11
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("user_role")
public class UserRole extends BaseDO {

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
     * 用户id
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 角色id
     */
    @TableField("role_id")
    private Long roleId;
}
