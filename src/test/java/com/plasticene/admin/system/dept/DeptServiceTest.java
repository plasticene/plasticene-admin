package com.plasticene.admin.system.dept;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.plasticene.admin.system.dept.dao.DeptDAO;
import com.plasticene.admin.system.dept.entity.Dept;
import com.plasticene.admin.system.dept.model.param.DeptParam;
import com.plasticene.admin.system.dept.model.vo.DeptVO;
import com.plasticene.admin.system.dept.service.impl.DeptServiceImpl;
import com.plasticene.admin.system.user.dao.UserDAO;
import com.plasticene.admin.system.user.entity.User;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 验证部门负责人保存、回显、清空和组织约束。
 *
 * @author ZFJ
 * @since 2026-12-01
 */
@ExtendWith(MockitoExtension.class)
class DeptServiceTest {
    @InjectMocks
    private DeptServiceImpl service;
    @Mock
    private DeptDAO deptDAO;
    @Mock
    private UserDAO userDAO;

    @BeforeAll
    static void initializeMetadata() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new Configuration(), "");
        TableInfoHelper.initTableInfo(assistant, Dept.class);
        TableInfoHelper.initTableInfo(assistant, User.class);
    }

    @BeforeEach
    void setUp() {
        LoginUser loginUser = new LoginUser();
        loginUser.setOrgId(3L);
        LoginUserHolder.set(loginUser);
    }

    @AfterEach
    void tearDown() {
        LoginUserHolder.remove();
    }

    @Test
    void createsAndReturnsDepartmentHead() {
        User leader = new User();
        leader.setOrgId(3L);
        leader.setStatus(1);
        when(userDAO.selectById(11L)).thenReturn(leader);
        DeptParam param = new DeptParam();
        param.setLeader(11L);

        service.create(param);
        ArgumentCaptor<Dept> inserted = ArgumentCaptor.forClass(Dept.class);
        verify(deptDAO).insert(inserted.capture());
        assertEquals(11L, inserted.getValue().getLeader());
        when(deptDAO.selectById(10L)).thenReturn(inserted.getValue());
        assertEquals(11L, service.detail(10L).getLeader());
    }

    @Test
    @SuppressWarnings("unchecked")
    void departmentTreeResolvesHeadsWithOneOrganizationScopedQuery() {
        Dept parent = new Dept();
        parent.setId(10L);
        parent.setParentId(0L);
        parent.setLeader(11L);
        Dept child = new Dept();
        child.setId(20L);
        child.setParentId(10L);
        child.setLeader(12L);
        when(deptDAO.selectList(any(Wrapper.class))).thenReturn(List.of(parent, child));
        doCallRealMethod().when(userDAO).getNicknameMap(3L, List.of(11L, 12L));
        User leader = new User();
        leader.setId(11L);
        leader.setStatus(0);
        leader.setNickname("停用负责人");
        when(userDAO.selectList(any(Wrapper.class))).thenReturn(List.of(leader));

        List<DeptVO> tree = service.tree(null);

        assertEquals("停用负责人", tree.getFirst().getLeaderName());
        assertNull(tree.getFirst().getChildren().getFirst().getLeaderName());
        ArgumentCaptor<Wrapper<User>> query = ArgumentCaptor.forClass(Wrapper.class);
        verify(userDAO).selectList(query.capture());
        assertTrue(query.getValue().getSqlSegment().contains("org_id ="));
        assertTrue(query.getValue().getSqlSegment().contains("id IN"));
    }

    @Test
    void rejectsDisabledOrCrossOrganizationHead() {
        User leader = new User();
        leader.setOrgId(3L);
        leader.setStatus(0);
        when(userDAO.selectById(11L)).thenReturn(leader);
        DeptParam param = new DeptParam();
        param.setId(10L);
        param.setLeader(11L);
        assertThrows(BizException.class, () -> service.update(param));

        leader.setOrgId(4L);
        leader.setStatus(1);
        assertThrows(BizException.class, () -> service.update(param));
        verify(deptDAO, never()).update(any(Dept.class), any(Wrapper.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void explicitNullClearsDepartmentHead() {
        DeptParam param = new DeptParam();
        param.setId(10L);
        param.setLeader(null);
        service.update(param);

        ArgumentCaptor<LambdaUpdateWrapper<Dept>> update = ArgumentCaptor.forClass(LambdaUpdateWrapper.class);
        verify(deptDAO).update(any(Dept.class), update.capture());
        assertTrue(update.getValue().getSqlSet().startsWith("leader="));
        assertTrue(update.getValue().getParamNameValuePairs().containsValue(null));
        assertTrue(update.getValue().getSqlSegment().contains("org_id"));
    }
}
