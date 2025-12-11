package com.plasticene.admin;

import com.plasticene.boot.mybatis.core.generator.CodeGenerator;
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
    private CodeGenerator codeGenerator;

    @Test
    public void testCodeGenerator() {
        codeGenerator.generate("ZFJ", List.of("role", "user_role", "menu", "role_menu"), null);
    }
}
