package com.plasticene.admin.flow.demo.purchase.dao;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.plasticene.admin.flow.demo.purchase.entity.PurchaseApply;
import com.plasticene.admin.flow.demo.purchase.model.param.PurchaseApplyParam;
import com.plasticene.boot.common.pojo.PageQuery;
import com.plasticene.boot.common.pojo.PageResult;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.scripting.defaults.DefaultParameterHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 验证采购 Mapper 的 JSON 映射、租户约束、锁及终态更新保护。
 * @author ZFJ
 * @since 2026-11-26
 */
class PurchaseApplyMapperTest {
    private final MybatisConfiguration configuration = new MybatisConfiguration();
    private final PurchaseApplyMapper mapper = mock(PurchaseApplyMapper.class, CALLS_REAL_METHODS);

    @BeforeEach
    void registerMapper() {
        configuration.addMapper(PurchaseApplyMapper.class);
    }

    @Test
    void shouldPreserveIdempotentInsertAndRoundTripPurposesAsJson() throws Exception {
        var param = new PurchaseApplyParam();
        param.setPurposes(List.of("office", "project"));
        var values = Map.of("param", param, "orgId", 3L, "userId", 8L);
        var statement = configuration.getMappedStatement(PurchaseApplyMapper.class.getName() + ".insertIfAbsent");
        var bound = statement.getBoundSql(values);
        assertTrue(bound.getSql().contains("ON DUPLICATE KEY UPDATE id = id"));
        var jdbc = mock(PreparedStatement.class);
        new DefaultParameterHandler(statement, values, bound).setParameters(jdbc);
        int index = -1;
        for (int i = 0; i < bound.getParameterMappings().size(); i++) {
            if (bound.getParameterMappings().get(i).getProperty().equals("param.purposes")) {
                index = i + 1;
            }
        }
        assertTrue(index > 0);
        var json = ArgumentCaptor.forClass(String.class);
        verify(jdbc).setString(eq(index), json.capture());
        assertEquals(param.getPurposes(), new ObjectMapper().readValue(json.getValue(), List.class));
        var mapping = configuration.getMappedStatement(PurchaseApplyMapper.class.getName() + ".selectList")
                .getResultMaps().getFirst().getResultMappings().stream()
                .filter(item -> "purposes".equals(item.getProperty())).findFirst().orElseThrow();
        var row = mock(ResultSet.class);
        when(row.getString("purposes")).thenReturn(json.getValue());
        assertEquals(param.getPurposes(), mapping.getTypeHandler().getResult(row, "purposes"));
    }

    @Test
    void shouldScopeReadQueriesAndRetainOptionalRowLock() {
        doReturn(null).when(mapper).selectOne(any(Wrapper.class));
        mapper.lockByRequest(3L, "request-1");
        mapper.find(3L, 7L, true);
        mapper.find(3L, 7L, false);
        var wrappers = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper, times(3)).selectOne(wrappers.capture());
        var captured = wrappers.getAllValues();
        for (var wrapper : captured) {
            String sql = selectSql(wrapper);
            assertTrue(sql.contains("org_id ="));
            assertTrue(((AbstractWrapper<?, ?, ?>) wrapper).getParamNameValuePairs().containsValue(3L));
        }
        assertTrue(selectSql(captured.get(0)).contains("request_no ="));
        assertTrue(selectSql(captured.get(0)).endsWith("FOR UPDATE"));
        assertTrue(selectSql(captured.get(1)).endsWith("FOR UPDATE"));
        assertFalse(selectSql(captured.get(2)).contains("FOR UPDATE"));
    }

    @Test
    void shouldGuardInstanceBindingAndTerminalUpdate() {
        doReturn(1).when(mapper).update(isNull(), any(Wrapper.class));
        mapper.bindInstance(3L, 7L, 21L);
        assertEquals(1, mapper.finish(3L, 7L, 21L, 1));
        var wrappers = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper, times(2)).update(isNull(), wrappers.capture());
        var statement = configuration.getMappedStatement(PurchaseApplyMapper.class.getName() + ".update");
        String binding = statement.getBoundSql(Map.of("ew", wrappers.getAllValues().get(0))).getSql();
        assertTrue(binding.contains("instance_id IS NULL"));
        String finish = statement.getBoundSql(Map.of("ew", wrappers.getAllValues().get(1))).getSql();
        assertTrue(finish.contains("org_id ="));
        assertTrue(finish.contains("instance_id ="));
        assertTrue(finish.contains("status ="));
        assertTrue(wrappers.getAllValues().get(1).getCustomSqlSegment().contains("id ="));
    }

    @Test
    void shouldUseProjectPaginationWithApplicantScopeAndStableOrdering() {
        doReturn(new PageResult<>(List.of(), 0L, 0L)).when(mapper)
                .selectPage(any(PageQuery.class), any(Wrapper.class));
        var query = new PageQuery(2, 20);
        mapper.page(query, 3L, 8L);
        var wrapper = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).selectPage(eq(query), wrapper.capture());
        String sql = selectSql(wrapper.getValue());
        assertTrue(sql.contains("org_id ="));
        assertTrue(sql.contains("created_by ="));
        assertTrue(sql.contains("ORDER BY created_time DESC,id DESC"));
    }

    private String selectSql(Wrapper<?> wrapper) {
        return configuration.getMappedStatement(PurchaseApplyMapper.class.getName() + ".selectList")
                .getBoundSql(Map.of("ew", wrapper)).getSql().trim();
    }
}
