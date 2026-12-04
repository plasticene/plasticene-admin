package com.plasticene.admin.flow.demo.purchase.config;

import com.plasticene.admin.flow.demo.purchase.service.PurchaseApplyService;
import com.plasticene.boot.flow.core.api.service.FlowBusinessApprovalApi;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

    @Test
    void shouldUseConfiguredCodeForRegistrationVariablesAndStartupInitialization() throws Exception {
        var configuration = new PurchaseFlowConfiguration();
        String configuredCode = "purchase-request-approval";
        ReflectionTestUtils.setField(configuration, "processCode", configuredCode);

        assertEquals(configuredCode, configuration.purchaseBusinessApproval().code());
        assertNull(configuration.flowBusinessVariableProvider().getSchema(3L, PurchaseApplyService.PROCESS_CODE));
        assertNotNull(configuration.flowBusinessVariableProvider().getSchema(3L, configuredCode));

        var initialized = new ArrayList<String>();
        FlowBusinessApprovalApi approvals = (orgId, codes, managerIds) -> {
            assertEquals(3L, orgId);
            assertEquals(List.of(7L), managerIds);
            initialized.addAll(codes);
            return List.of(new FlowBusinessApprovalApi.Result(
                    configuredCode, FlowBusinessApprovalApi.Status.CONFLICT, "模型 ID=11"));
        };
        configuration.purchaseApprovalInitializer(approvals, 3L, List.of(7L)).run(null);
        assertEquals(List.of(configuredCode), initialized);
    }

}
