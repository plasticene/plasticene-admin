package com.plasticene.admin.flow.demo.purchase.config;

import com.plasticene.admin.flow.demo.purchase.config.PurchaseFlowConfiguration;
import com.plasticene.admin.flow.demo.purchase.service.PurchaseApplyService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 验证采购审批模型变量契约及其他业务的默认行为。
 * @author ZFJ
 * @since 2026-11-26
 */
class PurchaseFlowConfigurationTest {
    @Test
    void shouldProvideOnlyPurchaseVariables() {
        var provider = new PurchaseFlowConfiguration().flowBusinessVariableProvider();
        assertNull(provider.getSchema(3L, "other-business"));
        var fields = provider.getSchema(3L, PurchaseApplyService.PROCESS_CODE).getFields();
        assertEquals(3, fields.size());
        assertEquals("amount", fields.get(0).getField());
        assertEquals(1, fields.get(0).getType());
        assertEquals("category", fields.get(1).getField());
        assertEquals(0, fields.get(1).getType());
        assertEquals("urgent", fields.get(2).getField());
        assertEquals(1, fields.get(2).getType());
    }
}
