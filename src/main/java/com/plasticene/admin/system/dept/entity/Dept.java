package com.plasticene.admin.system.dept.entity;

import lombok.EqualsAndHashCode;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.plasticene.boot.mybatis.core.metadata.BaseDO;
import lombok.Data;


/**
 * <p>
 * 部门
 * </p>
 *
 * @author ZFJ
 * @since 2026-01-09
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("dept")
public class Dept extends BaseDO {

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
     * 部门名称
     */
    @TableField("name")
    private String name;

    /**
     * 父级部门id
     */
    @TableField("parent_id")
    private Long parentId;

    /**
     * 部门负责人用户 ID
     */
    @TableField("leader")
    private Long leader;

    /**
     * 状态 0：关闭  1：启用
     */
    @TableField("status")
    private Integer status;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
}
