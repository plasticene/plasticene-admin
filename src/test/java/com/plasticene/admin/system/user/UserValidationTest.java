package com.plasticene.admin.system.user;

import com.plasticene.admin.system.user.model.param.UserCreateParam;
import com.plasticene.admin.system.user.model.param.UserPasswordResetParam;
import com.plasticene.admin.system.user.model.param.UserUpdateParam;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 用户字段规则及请求边界校验测试。
 *
 * @author ZFJ
 * @since 2026-11-27
 */
class UserValidationTest {
    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc12", "1abcde", "ab-cde", "abcdef\n", "中文用户名", ""})
    void rejectsInvalidUsername(String username) {
        UserCreateParam param = validUser();
        param.setUsername(username);
        assertFalse(validator.validateProperty(param, "username").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Abcd123", "abcdefgh", "12345678", "Abc 1234", "Abcd1234\n", "Abc\u00a01234", ""})
    void rejectsInvalidPasswordForCreateAndReset(String password) {
        UserCreateParam create = validUser();
        create.setPassword(password);
        UserPasswordResetParam reset = new UserPasswordResetParam();
        reset.setId(1L);
        reset.setPassword(password);
        assertFalse(validator.validateProperty(create, "password").isEmpty());
        assertFalse(validator.validate(reset).isEmpty());
    }

    @Test
    void acceptsExactUsernameAndPasswordBoundaries() {
        UserCreateParam param = validUser();
        param.setUsername("Abc_12");
        param.setPassword("Abcd1234");
        assertTrue(validator.validate(param).isEmpty());
        param.setUsername("A" + "a".repeat(31));
        param.setPassword("A" + "1".repeat(31));
        assertTrue(validator.validate(param).isEmpty());
        param.setUsername("A" + "a".repeat(32));
        param.setPassword("A" + "1".repeat(32));
        assertEquals(2, validator.validate(param).stream().map(v -> v.getPropertyPath().toString()).distinct().count());
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "12345678901", "+8613812345678", "13812345678\n", ""})
    void rejectsInvalidMobile(String mobile) {
        UserCreateParam param = validUser();
        param.setMobile(mobile);
        assertFalse(validator.validateProperty(param, "mobile").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"user@", "user@localhost", "user @example.com", ""})
    void rejectsInvalidEmail(String email) {
        UserCreateParam param = validUser();
        param.setEmail(email);
        assertFalse(validator.validateProperty(param, "email").isEmpty());
    }

    @Test
    void validatesNicknameAndEmailLength() {
        UserCreateParam param = validUser();
        param.setNickname(" ");
        assertFalse(validator.validateProperty(param, "nickname").isEmpty());
        param.setNickname("张".repeat(33));
        assertFalse(validator.validateProperty(param, "nickname").isEmpty());
        param.setEmail("a".repeat(38) + "@example.com");
        assertTrue(validator.validateProperty(param, "email").isEmpty());
        param.setEmail("a".repeat(39) + "@example.com");
        assertFalse(validator.validateProperty(param, "email").isEmpty());
    }

    @Test
    void editRequiresIdButNoPassword() {
        UserCreateParam create = validUser();
        UserUpdateParam update = new UserUpdateParam();
        update.setUsername(create.getUsername());
        update.setNickname(create.getNickname());
        update.setMobile(create.getMobile());
        update.setEmail(create.getEmail());
        assertFalse(validator.validate(update).isEmpty());
        update.setId(1L);
        assertTrue(validator.validate(update).isEmpty());
        update.setId(0L);
        assertFalse(validator.validate(update).isEmpty());
    }

    private UserCreateParam validUser() {
        UserCreateParam param = new UserCreateParam();
        param.setUsername("tester01");
        param.setPassword("Test1234");
        param.setNickname("测试用户");
        param.setMobile("13812345678");
        param.setEmail("user@example.com");
        return param;
    }
}
