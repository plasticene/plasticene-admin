package com.plasticene.admin.system.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.plasticene.admin.system.user.entity.User;
import com.plasticene.admin.system.user.model.param.UserCreateParam;
import com.plasticene.admin.system.user.model.vo.UserVO;
import com.plasticene.boot.common.utils.PtcBeanUtils;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * 用户接口敏感字段及参数校验回归测试。
 *
 * @author ZFJ
 * @since 2026-11-27
 */
class UserContractTest {

    @Test
    void responseMustNotExposePassword() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setPassword("Test1234");
        UserVO vo = PtcBeanUtils.copy(user, UserVO.class);
        assertFalse(new ObjectMapper().valueToTree(vo).has("password"));
    }

    @Test
    void invalidUserFieldsMustBeRejected() {
        UserCreateParam param = new UserCreateParam();
        param.setUsername("bad!");
        param.setPassword("short");
        param.setMobile("123");
        param.setEmail("invalid");
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertFalse(factory.getValidator().validate(param).isEmpty());
        }
    }
}
