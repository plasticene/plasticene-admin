package com.plasticene.admin.system.menu.model.param;

import com.plasticene.admin.system.menu.enums.MenuTypeEnum;
import com.plasticene.boot.web.core.validator.EnumValue;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
* <p>
* 菜单
* </p>
*
* @author ZFJ
* @since 2025-12-11
*/
@Data
@Schema(description = "菜单")
public class MenuParam {
    @Schema(description = "主键")
    private Long id;
    @Schema(description = "菜单名称")
    @NotBlank(message = "{admin.validation.menuNameRequired}")
    private String name;
    @Schema(description = "菜单英文名称，可用空字符串清除")
    @Size(max = 100, message = "{admin.validation.menuEnglishNameLength}")
    private String nameEn;
    @Schema(description = "父级id")
    private Long parentId;
    @Schema(description = "菜单类型 0：目录  1：菜单  2：按钮")
    @NotNull(message = "{admin.validation.menuTypeRequired}")
    @EnumValue(linkEnum = MenuTypeEnum.class)
    private Integer type;
    @Schema(description = "菜单路径")
    private String path;
    @Schema(description = "菜单图标")
    private String icon;
    @Schema(description = "菜单组件")
    private String component;
    @Schema(description = "组件名称")
    private String componentName;
    @Schema(description = "序号")
    private Integer seq;
    @Schema(description = "是否启用 0：否  1：是")
    private Integer status;
    @Schema(description = "权限标识")
    private String permission;
}
