package com.plasticene.admin.system;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.plasticene.admin.PlasticeneAdminApplication;
import java.util.Arrays;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.annotation.MapperScan;
import org.mybatis.spring.mapper.ClassPathMapperScanner;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证按业务分包后的 Mapper 扫描和 XML 类型关联，无需连接数据库。
 * @author ZFJ
 * @since 2026-11-26
 */
class SystemMapperConfigurationTest {
    @Test
    void shouldDiscoverAllSystemMappersAndParseTheirXml() throws Exception {
        var registry = new DefaultListableBeanFactory();
        var scanner = new ClassPathMapperScanner(registry);
        scanner.registerFilters();
        var packages = PlasticeneAdminApplication.class.getAnnotation(MapperScan.class).basePackages();
        scanner.scan(packages);
        for (String name : new String[]{"userDAO", "userRoleDAO", "deptDAO", "roleDAO", "roleMenuDAO", "menuDAO"}) {
            assertTrue(registry.containsBeanDefinition(name), name);
        }
        assertEquals(6, Arrays.stream(registry.getBeanDefinitionNames())
                .filter(name -> name.endsWith("DAO")).count());
        assertTrue(registry.containsBeanDefinition("purchaseApplyMapper"));
        var configuration = new MybatisConfiguration();
        var resources = new PathMatchingResourcePatternResolver().getResources("classpath*:/mapper/*Mapper.xml");
        assertTrue(resources.length >= 6);
        for (var resource : resources) {
            try (var input = resource.getInputStream()) {
                new XMLMapperBuilder(input, configuration, resource.toString(), configuration.getSqlFragments()).parse();
            }
        }
        assertTrue(configuration.hasStatement("com.plasticene.admin.system.user.dao.UserRoleDAO.listRolesByUserId"));
    }
}
