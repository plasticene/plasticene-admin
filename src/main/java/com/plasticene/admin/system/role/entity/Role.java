package com.plasticene.admin.system.role.entity;

import lombok.EqualsAndHashCode;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.plasticene.boot.mybatis.core.metadata.BaseDO;
import lombok.Data;


/**
 * <p>
 * 角色
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-11
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("role")
public class Role extends BaseDO {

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
     * 角色名称
     */
    @TableField("name")
    private String name;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 状态 0：关闭  1：启用
     */
    @TableField("status")
    private Integer status;
}
