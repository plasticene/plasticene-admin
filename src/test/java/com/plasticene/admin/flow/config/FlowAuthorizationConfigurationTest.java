package com.plasticene.admin.flow.config;

import com.plasticene.boot.common.user.LoginUser;
import com.plasticene.boot.flow.core.api.spi.FlowAction;
import com.plasticene.boot.flow.core.api.spi.FlowResource;
import java.util.EnumSet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证流程操作的组织边界及后台管理员权限。
 * @author ZFJ
 * @since 2026-11-26
 */
class FlowAuthorizationConfigurationTest {
    @Test
    void shouldAllowAllSameOrganizationActionsExceptDeletionForRegularUsers() {
        var policy = new FlowAuthorizationConfiguration().flowAuthorizationPolicy();
        var actor = new LoginUser();
        actor.setId(8L);
        actor.setOrgId(3L);
        actor.setIsAdmin(0);
        var own = new FlowResource(3L, "model", "21", 21L, null, null, null, null, null);
        var other = new FlowResource(4L, "model", "22", 22L, null, null, null, null, null);
        var adminOnlyActions = EnumSet.of(FlowAction.MODEL_DELETE, FlowAction.FORM_DELETE,
                FlowAction.CATEGORY_DELETE);

        assertTrue(policy.isAllowed(actor, FlowAction.DASHBOARD_READ, own));
        for (FlowAction action : FlowAction.values()) {
            assertEquals(!adminOnlyActions.contains(action), policy.isAllowed(actor, action, own), action.name());
            assertFalse(policy.isAllowed(actor, action, other), action.name());
        }

        actor.setIsAdmin(1);
        for (FlowAction action : FlowAction.values()) {
            assertTrue(policy.isAllowed(actor, action, own), action.name());
            assertFalse(policy.isAllowed(actor, action, other), action.name());
        }
    }
}
