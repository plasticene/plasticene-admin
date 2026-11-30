package com.plasticene.admin.system.menu;

import com.plasticene.admin.system.menu.controller.MenuController;
import com.plasticene.admin.system.menu.dao.MenuDAO;
import com.plasticene.admin.system.menu.entity.Menu;
import com.plasticene.admin.system.menu.model.param.MenuParam;
import com.plasticene.admin.system.menu.service.impl.MenuServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 校验菜单英文名称的写入、清除和接口回显。
 *
 * @author ZFJ
 * @since 2026-11-30
 */
class MenuServiceImplTest {

    private final MenuDAO menuDAO = mock(MenuDAO.class);
    private final MenuServiceImpl menuService = new MenuServiceImpl();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(menuService, "menuDAO", menuDAO);
        ReflectionTestUtils.setField(menuService, "baseMapper", menuDAO);
    }

    @Test
    void createsMenuWithTrimmedEnglishName() {
        MenuParam param = new MenuParam();
        param.setName("合同管理");
        param.setNameEn("  Contract Management  ");

        menuService.create(param);

        ArgumentCaptor<Menu> inserted = ArgumentCaptor.forClass(Menu.class);
        verify(menuDAO).insert(inserted.capture());
        assertEquals("合同管理", inserted.getValue().getName());
        assertEquals("Contract Management", inserted.getValue().getNameEn());
    }

    @Test
    void distinguishesAnOmittedEnglishNameFromClearingIt() {
        MenuParam param = new MenuParam();
        param.setId(7L);
        param.setName("合同管理");

        menuService.update(param);
        param.setNameEn("  ");
        menuService.update(param);

        ArgumentCaptor<Menu> updates = ArgumentCaptor.forClass(Menu.class);
        verify(menuDAO, times(2)).updateById(updates.capture());
        assertNull(updates.getAllValues().get(0).getNameEn());
        assertEquals("", updates.getAllValues().get(1).getNameEn());
    }

    @Test
    void returnsBothNamesInMenuTreeAndDetails() {
        Menu root = new Menu();
        root.setId(6L);
        root.setParentId(0L);
        root.setName("系统设置");
        root.setNameEn("System Settings");
        Menu item = new Menu();
        item.setId(7L);
        item.setParentId(6L);
        item.setName("菜单管理");
        item.setNameEn("Menu Management");
        when(menuDAO.selectList(any())).thenReturn(List.of(root, item));
        when(menuDAO.selectById(7L)).thenReturn(item);
        MenuController controller = new MenuController();
        ReflectionTestUtils.setField(controller, "menuService", menuService);

        var rootResult = controller.listAll().getData().getFirst();
        assertEquals("System Settings", rootResult.getNameEn());
        assertEquals("菜单管理", rootResult.getChildren().getFirst().getName());
        assertEquals("Menu Management", rootResult.getChildren().getFirst().getNameEn());
        assertEquals("Menu Management", controller.detail(7L).getData().getNameEn());
    }
}
