package com.plasticene.admin.flow.config;

import com.plasticene.boot.common.user.LoginUser;
import com.plasticene.boot.flow.core.api.spi.FlowAction;
import com.plasticene.boot.flow.core.api.spi.FlowResource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证流程操作的组织边界及后台管理员权限。
 * @author ZFJ
 * @since 2026-11-26
 */
class FlowAuthorizationConfigurationTest {
    @Test
    void shouldRestrictManagementToAdministratorsInSameOrganization() {
        var policy = new FlowAuthorizationConfiguration().flowAuthorizationPolicy();
        var actor = new LoginUser();
        actor.setId(8L);
        actor.setOrgId(3L);
        actor.setIsAdmin(0);
        var own = new FlowResource(3L, "model", "21", 21L, null, null, null, null, null);
        var other = new FlowResource(4L, "model", "22", 22L, null, null, null, null, null);
        assertTrue(policy.isAllowed(actor, FlowAction.INSTANCE_START, own));
        assertTrue(policy.isAllowed(actor, FlowAction.TASK_APPROVE, own));
        assertFalse(policy.isAllowed(actor, FlowAction.MODEL_PUBLISH, own));
        assertFalse(policy.isAllowed(actor, FlowAction.EVENT_RETRY, own));
        actor.setIsAdmin(1);
        assertTrue(policy.isAllowed(actor, FlowAction.MODEL_PUBLISH, own));
        assertTrue(policy.isAllowed(actor, FlowAction.EVENT_RETRY, own));
        for (FlowAction action : FlowAction.values()) {
            assertFalse(policy.isAllowed(actor, action, other));
        }
    }
}
