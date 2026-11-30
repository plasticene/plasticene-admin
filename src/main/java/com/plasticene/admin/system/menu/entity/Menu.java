package com.plasticene.admin.system.menu.entity;

import lombok.EqualsAndHashCode;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.plasticene.boot.mybatis.core.metadata.BaseDO;
import lombok.Data;


/**
 * <p>
 * 菜单
 * </p>
 *
 * @author ZFJ
 * @since 2025-12-11
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("menu")
public class Menu extends BaseDO {

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 菜单名称
     */
    @TableField("name")
    private String name;

    /** 菜单英文名称。 */
    private String nameEn;

    /**
     * 父级id
     */
    @TableField("parent_id")
    private Long parentId;

    /**
     * 菜单类型 0：目录  1：菜单  2：按钮
     */
    @TableField("type")
    private Integer type;

    /**
     * 菜单路径
     */
    @TableField("path")
    private String path;

    /**
     * 菜单图标
     */
    @TableField("icon")
    private String icon;

    /**
     * 菜单组件
     */
    @TableField("component")
    private String component;

    /**
     * 组件名称
     */
    @TableField("component_name")
    private String componentName;

    /**
     * 序号
     */
    @TableField("seq")
    private Integer seq;

    /**
     * 是否启用 0：否  1：是
     */
    @TableField("status")
    private Integer status;

    /**
     * 权限标识
     */
    @TableField("permission")
    private String permission;
}
