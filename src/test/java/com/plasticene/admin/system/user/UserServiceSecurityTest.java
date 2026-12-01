package com.plasticene.admin.system.user;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.plasticene.admin.system.dept.service.DeptService;
import com.plasticene.admin.system.role.service.RoleService;
import com.plasticene.admin.system.user.controller.UserController;
import com.plasticene.admin.system.user.dao.UserDAO;
import com.plasticene.admin.system.user.dao.UserRoleDAO;
import com.plasticene.admin.system.user.entity.User;
import com.plasticene.admin.system.user.model.param.UserCreateParam;
import com.plasticene.admin.system.user.model.param.UserPasswordResetParam;
import com.plasticene.admin.system.user.model.param.UserUpdateParam;
import com.plasticene.admin.system.user.model.query.UserQuery;
import com.plasticene.admin.system.user.service.impl.UserManagementAccess;
import com.plasticene.admin.system.user.service.impl.UserRoleServiceImpl;
import com.plasticene.admin.system.user.service.impl.UserServiceImpl;
import com.plasticene.boot.common.exception.BizException;
import com.plasticene.boot.common.pojo.PageResult;
import com.plasticene.boot.common.user.LoginUser;
import com.plasticene.boot.common.user.LoginUserHolder;
import com.plasticene.boot.web.core.global.GlobalExceptionHandler;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

/**
 * 用户管理写权限、用户编辑和用户名唯一性的安全回归测试。
 *
 * @author ZFJ
 * @since 2026-11-27
 */
@ExtendWith(MockitoExtension.class)
class UserServiceSecurityTest {
    @InjectMocks
    private UserServiceImpl service;
    @InjectMocks
    private UserRoleServiceImpl userRoleService;
    @Mock
    private UserDAO userDAO;
    @Mock
    private UserRoleDAO userRoleDAO;
    @Mock
    private DeptService deptService;
    @Mock
    private RoleService roleService;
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
        UserManagementAccess access = new UserManagementAccess(userDAO);
        ReflectionTestUtils.setField(service, "userManagementAccess", access);
        ReflectionTestUtils.setField(service, "userRoleService", userRoleService);
        ReflectionTestUtils.setField(userRoleService, "userManagementAccess", access);
        UserController controller = new UserController();
        ReflectionTestUtils.setField(controller, "userService", service);
        ReflectionTestUtils.setField(controller, "userRoleService", userRoleService);
        mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @AfterEach
    void tearDown() {
        LoginUserHolder.remove();
    }

    @Test
    void editIgnoresInjectedPasswordAndPrivilegeFields() throws Exception {
        logInAsSuperAdmin();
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
        logInAsSuperAdmin();
        when(userDAO.selectCount(any())).thenReturn(1L);
        UserCreateParam param = new UserCreateParam();
        param.setUsername("tester01");
        assertEquals("用户名已存在", assertThrows(BizException.class, () -> service.create(param)).getMessage());
        verify(userDAO, never()).insert(any(User.class));
    }

    @Test
    void translatesConcurrentDuplicateInsert() {
        logInAsSuperAdmin();
        when(userDAO.insert(any(User.class))).thenThrow(new DuplicateKeyException("unique username"));
        UserCreateParam param = new UserCreateParam();
        param.setUsername("tester01");
        assertEquals("用户名已存在", assertThrows(BizException.class, () -> service.create(param)).getMessage());
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void editExcludesCurrentUserFromUniquenessCheck() {
        logInAsSuperAdmin();
        when(userDAO.selectById(10L)).thenReturn(user(10L, 3L, 0));
        UserUpdateParam param = updateParam();
        service.update(param);
        ArgumentCaptor<Wrapper<User>> query = ArgumentCaptor.forClass((Class) Wrapper.class);
        verify(userDAO).selectCount(query.capture());
        assertTrue(query.getValue().getSqlSegment().contains("id <>"));
        verify(userDAO).update(any(User.class), any(Wrapper.class));
    }

    @Test
    void createsAndReturnsDirectLeader() {
        logInAsSuperAdmin();
        User leader = user(11L, 3L, 0);
        leader.setStatus(1);
        when(userDAO.selectById(11L)).thenReturn(leader);
        UserCreateParam param = new UserCreateParam();
        param.setUsername("tester01");
        param.setLeader(11L);

        service.create(param);
        ArgumentCaptor<User> inserted = ArgumentCaptor.forClass(User.class);
        verify(userDAO).insert(inserted.capture());
        assertEquals(11L, inserted.getValue().getLeader());
        when(userDAO.selectById(10L)).thenReturn(inserted.getValue());
        assertEquals(11L, service.detail(10L).getLeader());
    }

    @Test
    void userPageReturnsDirectLeaderNameFromCurrentOrganization() throws Exception {
        User employee = user(10L, 3L, 0);
        employee.setLeader(11L);
        when(userDAO.selectPage(any(UserQuery.class), any(Wrapper.class)))
                .thenReturn(new PageResult<>(List.of(employee), 1L, 1L));
        when(userDAO.getNicknameMap(3L, List.of(11L))).thenReturn(Map.of(11L, "直属上级"));

        mvc.perform(get("/user/page")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].leader").value(11))
                .andExpect(jsonPath("$.data.list[0].leaderName").value("直属上级"));
    }

    @Test
    void rejectsReportingCycleAndSelfAssignment() {
        logInAsSuperAdmin();
        User employee = user(10L, 3L, 0);
        employee.setStatus(1);
        User leader = user(11L, 3L, 0);
        leader.setStatus(1);
        leader.setLeader(10L);
        when(userDAO.selectById(10L)).thenReturn(employee);
        when(userDAO.selectList(any(Wrapper.class))).thenReturn(List.of(employee, leader));
        UserUpdateParam param = updateParam();
        param.setLeader(11L);
        assertThrows(BizException.class, () -> service.update(param));
        param.setLeader(10L);
        assertThrows(BizException.class, () -> service.update(param));
        verify(userDAO, never()).update(any(User.class), any(Wrapper.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void explicitNullClearsDirectLeader() throws Exception {
        logInAsSuperAdmin();
        when(userDAO.selectById(10L)).thenReturn(user(10L, 3L, 0));
        mvc.perform(put("/user").contentType(MediaType.APPLICATION_JSON).content("""
                {"id":10,"username":"tester01","nickname":"测试用户","mobile":"13812345678",
                 "email":"user@example.com","leader":null}
                """)).andExpect(status().isOk());
        ArgumentCaptor<LambdaUpdateWrapper<User>> update = ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
        verify(userDAO).update(any(User.class), update.capture());
        assertTrue(update.getValue().getSqlSet().startsWith("leader="));
        assertTrue(update.getValue().getParamNameValuePairs().containsValue(null));
    }

    @Test
    void rejectsDuplicateUsernameOnEdit() {
        logInAsSuperAdmin();
        when(userDAO.selectById(10L)).thenReturn(user(10L, 3L, 0));
        when(userDAO.selectCount(any())).thenReturn(1L);
        assertThrows(BizException.class, () -> service.update(updateParam()));
        verify(userDAO, never()).update(any(User.class), any(Wrapper.class));
    }

    @Test
    void rejectsCrossOrganizationEdit() {
        logInAsSuperAdmin();
        when(userDAO.selectById(10L)).thenReturn(user(10L, 4L, 0));
        assertThrows(BizException.class, () -> service.update(updateParam()));
        verify(userDAO, never()).update(any(User.class), any(Wrapper.class));
    }

    @Test
    void ordinaryUserCanReadButCannotWriteUserManagement() throws Exception {
        when(userDAO.selectById(8L)).thenReturn(user(8L, 3L, 0));
        when(userDAO.selectPage(any(UserQuery.class), any(Wrapper.class)))
                .thenReturn(new PageResult<>(List.of(), 0L, 0L));
        mvc.perform(get("/user/info")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.canManageUsers").value(false));
        mvc.perform(get("/user/page")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list").isArray());

        for (MockHttpServletRequestBuilder request : writeRequests()) {
            mvc.perform(request).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value(403));
        }
        verify(userDAO, never()).insert(any(User.class));
        verify(userDAO, never()).update(any(User.class), any(Wrapper.class));
        verify(userDAO, never()).deleteByIds(any());
        verify(userRoleDAO, never()).delete(any(Wrapper.class));
        verify(userRoleDAO, never()).insert(any(List.class));
    }

    @Test
    void superAdminCanUseAllUserManagementEndpoints() throws Exception {
        logInAsSuperAdmin();
        when(userDAO.selectById(10L)).thenReturn(user(10L, 3L, 0));
        mvc.perform(get("/user/info")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.canManageUsers").value(true));

        for (MockHttpServletRequestBuilder request : writeRequests()) {
            mvc.perform(request).andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0));
        }
        verify(userDAO).insert(any(User.class));
        verify(userDAO).deleteByIds(List.of(10L));
        verify(userRoleDAO).insert(any(List.class));
    }

    @Test
    void rejectsSuperAdminFromDifferentOrganizationThanSession() {
        when(userDAO.selectById(8L)).thenReturn(user(8L, 4L, 1));
        assertEquals(403, assertThrows(BizException.class, () -> service.delete(List.of(10L))).getCode());
        verify(userDAO, never()).deleteByIds(any());
    }

    @Test
    void rejectsCrossOrganizationPasswordReset() {
        logInAsSuperAdmin();
        when(userDAO.selectById(10L)).thenReturn(user(10L, 4L, 0));
        assertThrows(BizException.class, () -> service.resetPassword(resetParam()));
        verify(userDAO, never()).update(any(User.class), any(Wrapper.class));
    }

    @Test
    void adminCanResetPasswordInOwnOrganization() {
        logInAsSuperAdmin();
        when(userDAO.selectById(10L)).thenReturn(user(10L, 3L, 0));
        service.resetPassword(resetParam());
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userDAO).update(captor.capture(), any(Wrapper.class));
        assertEquals("Test1234", captor.getValue().getPassword());
        assertNull(captor.getValue().getUsername());
    }

    private void logInAsSuperAdmin() {
        when(userDAO.selectById(8L)).thenReturn(user(8L, 3L, 1));
    }

    private List<MockHttpServletRequestBuilder> writeRequests() {
        return List.of(
                post("/user").contentType(MediaType.APPLICATION_JSON).content("""
                        {"username":"tester02","password":"Test1234","nickname":"测试用户",
                         "mobile":"13812345678","email":"user@example.com"}
                        """),
                put("/user").contentType(MediaType.APPLICATION_JSON).content("""
                        {"id":10,"username":"tester01","nickname":"测试用户",
                         "mobile":"13812345678","email":"user@example.com"}
                        """),
                post("/user/role/assign").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":10,\"roleIds\":[2]}"),
                post("/user/password/reset").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":10,\"password\":\"Test1234\"}"),
                delete("/user").contentType(MediaType.APPLICATION_JSON).content("[10]"));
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
