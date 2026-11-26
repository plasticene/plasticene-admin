package com.plasticene.admin;

import com.plasticene.boot.mybatis.core.generator.GeneratorInfo;
import com.plasticene.boot.mybatis.core.utils.CodegenUtils;
import javax.sql.DataSource;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

/**
 * @author ZFJ
 * @since 2025/12/9
 */
@SpringBootTest
public class CodeGeneratorTest {

    @Resource
    private DataSource dataSource;

    @Test
    public void testCodeGenerator() {
        GeneratorInfo info = new GeneratorInfo();
        info.setDataSource(dataSource);
        info.setBasePackage("com.plasticene.admin.system.dept");
        info.setAuthor("ZFJ");
        info.setTables(List.of("dept"));
        CodegenUtils.generate(info);
    }
}
