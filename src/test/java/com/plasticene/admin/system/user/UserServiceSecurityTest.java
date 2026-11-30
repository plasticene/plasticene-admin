package com.plasticene.admin.system.user;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.plasticene.admin.system.user.controller.UserController;
import com.plasticene.admin.system.user.dao.UserDAO;
import com.plasticene.admin.system.user.entity.User;
import com.plasticene.admin.system.user.model.param.UserCreateParam;
import com.plasticene.admin.system.user.model.param.UserPasswordResetParam;
import com.plasticene.admin.system.user.model.param.UserUpdateParam;
import com.plasticene.admin.system.user.service.impl.UserServiceImpl;
import com.plasticene.boot.common.exception.BizException;
import com.plasticene.boot.common.user.LoginUser;
import com.plasticene.boot.common.user.LoginUserHolder;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

/**
 * 用户编辑、用户名唯一性及管理员重置密码的安全回归测试。
 *
 * @author ZFJ
 * @since 2026-11-27
 */
@ExtendWith(MockitoExtension.class)
class UserServiceSecurityTest {
    @InjectMocks
    private UserServiceImpl service;
    @Mock
    private UserDAO userDAO;
    private MockMvc mvc;

    @BeforeAll
    static void initializeMetadata() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new Configuration(), ""), User.class);
    }

    @BeforeEach
    void setUp() {
        LoginUser loginUser = new LoginUser();
        loginUser.setId(8L);
        loginUser.setOrgId(3L);
        LoginUserHolder.set(loginUser);
        UserController controller = new UserController();
        ReflectionTestUtils.setField(controller, "userService", service);
        mvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @AfterEach
    void tearDown() {
        LoginUserHolder.remove();
    }

    @Test
    void editIgnoresInjectedPasswordAndPrivilegeFields() throws Exception {
        when(userDAO.selectById(10L)).thenReturn(user(10L, 3L, 0));
        mvc.perform(put("/user").contentType(MediaType.APPLICATION_JSON).content("""
                {"id":10,"username":"tester01","nickname":"测试用户","mobile":"13812345678",
                 "email":"user@example.com","password":"Injected123","isAdmin":1,"orgId":99}
                """)).andExpect(status().isOk());
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userDAO).update(captor.capture(), any(Wrapper.class));
        assertNull(captor.getValue().getPassword());
        assertNull(captor.getValue().getIsAdmin());
        assertNull(captor.getValue().getOrgId());
        assertEquals("tester01", captor.getValue().getUsername());
    }

    @Test
    @ExtendWith(OutputCaptureExtension.class)
    void invalidCreateAndResetNeverReachDatabase(CapturedOutput output) throws Exception {
        mvc.perform(post("/user").contentType(MediaType.APPLICATION_JSON).content("""
                {"username":"bad!","password":"SensitiveSentinel","nickname":"用户","mobile":"123","email":"bad"}
                """)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.password").isNotEmpty());
        mvc.perform(post("/user/password/reset").contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":10,\"password\":\"SensitiveSentinel\"}")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.password").isNotEmpty());
        assertFalse(output.getAll().contains("SensitiveSentinel"));
        verifyNoInteractions(userDAO);
    }

    @Test
    void rejectsDuplicateUsernameOnCreate() {
        when(userDAO.selectCount(any())).thenReturn(1L);
        UserCreateParam param = new UserCreateParam();
        param.setUsername("tester01");
        assertEquals("用户名已存在", assertThrows(BizException.class, () -> service.create(param)).getMessage());
        verify(userDAO, never()).insert(any(User.class));
    }

    @Test
    void translatesConcurrentDuplicateInsert() {
        when(userDAO.insert(any(User.class))).thenThrow(new DuplicateKeyException("unique username"));
        UserCreateParam param = new UserCreateParam();
        param.setUsername("tester01");
        assertEquals("用户名已存在", assertThrows(BizException.class, () -> service.create(param)).getMessage());
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void editExcludesCurrentUserFromUniquenessCheck() {
        when(userDAO.selectById(10L)).thenReturn(user(10L, 3L, 0));
        UserUpdateParam param = updateParam();
        service.update(param);
        ArgumentCaptor<Wrapper<User>> query = ArgumentCaptor.forClass((Class) Wrapper.class);
        verify(userDAO).selectCount(query.capture());
        assertTrue(query.getValue().getSqlSegment().contains("id <>"));
        verify(userDAO).update(any(User.class), any(Wrapper.class));
    }

    @Test
    void rejectsDuplicateUsernameOnEdit() {
        when(userDAO.selectById(10L)).thenReturn(user(10L, 3L, 0));
        when(userDAO.selectCount(any())).thenReturn(1L);
        assertThrows(BizException.class, () -> service.update(updateParam()));
        verify(userDAO, never()).update(any(User.class), any(Wrapper.class));
    }

    @Test
    void rejectsCrossOrganizationEdit() {
        when(userDAO.selectById(10L)).thenReturn(user(10L, 4L, 0));
        assertThrows(BizException.class, () -> service.update(updateParam()));
        verify(userDAO, never()).update(any(User.class), any(Wrapper.class));
    }

    @Test
    void rejectsPasswordResetByOrdinaryUser() {
        when(userDAO.selectById(8L)).thenReturn(user(8L, 3L, 0));
        assertThrows(BizException.class, () -> service.resetPassword(resetParam()));
        verify(userDAO, never()).update(any(User.class), any(Wrapper.class));
    }

    @Test
    void rejectsCrossOrganizationPasswordReset() {
        when(userDAO.selectById(8L)).thenReturn(user(8L, 3L, 1));
        when(userDAO.selectById(10L)).thenReturn(user(10L, 4L, 0));
        assertThrows(BizException.class, () -> service.resetPassword(resetParam()));
        verify(userDAO, never()).update(any(User.class), any(Wrapper.class));
    }

    @Test
    void adminCanResetPasswordInOwnOrganization() {
        when(userDAO.selectById(8L)).thenReturn(user(8L, 3L, 1));
        when(userDAO.selectById(10L)).thenReturn(user(10L, 3L, 0));
        service.resetPassword(resetParam());
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userDAO).update(captor.capture(), any(Wrapper.class));
        assertEquals("Test1234", captor.getValue().getPassword());
        assertNull(captor.getValue().getUsername());
    }

    private UserUpdateParam updateParam() {
        UserUpdateParam param = new UserUpdateParam();
        param.setId(10L);
        param.setUsername("tester01");
        return param;
    }

    private UserPasswordResetParam resetParam() {
        UserPasswordResetParam param = new UserPasswordResetParam();
        param.setId(10L);
        param.setPassword("Test1234");
        return param;
    }

    private User user(Long id, Long orgId, Integer isAdmin) {
        User user = new User();
        user.setId(id);
        user.setOrgId(orgId);
        user.setIsAdmin(isAdmin);
        return user;
    }
}
