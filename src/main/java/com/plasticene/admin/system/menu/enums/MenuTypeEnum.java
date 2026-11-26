package com.plasticene.admin.system.menu.enums;

import com.plasticene.boot.web.core.validator.CheckEnumValue;
import lombok.Getter;

import java.util.List;
import java.util.stream.Stream;

/**
 * @author ZFJ
 * @since 2026/1/4
 */

@Getter
public enum MenuTypeEnum  implements CheckEnumValue<Integer> {
    DIRECTORY(0, "目录"),
    MENU(1, "菜单"),
    BUTTON(2, "按钮");



    private final int code;
    private final String name;

    MenuTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    @Override
    public List<Integer> getEnumValue() {
        return Stream.of(values()).map(MenuTypeEnum::getCode).toList();
    }
}
