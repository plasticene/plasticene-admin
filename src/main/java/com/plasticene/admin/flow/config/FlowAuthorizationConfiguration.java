package com.plasticene.admin.flow.config;

import com.plasticene.boot.flow.core.api.spi.FlowAuthorizationPolicy;
import java.util.Objects;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 使用后台登录身份授权流程操作。
 * @author ZFJ
 * @since 2026-11-26
 */
@Configuration(proxyBeanMethods = false)
public class FlowAuthorizationConfiguration {
    /** 提供同组织内的流程权限策略，模型、表单和分类的删除仅允许管理员执行。 */
    @Bean
    public FlowAuthorizationPolicy flowAuthorizationPolicy() {
        return (actor, action, resource) -> {
            if (!Objects.equals(actor.getOrgId(), resource.orgId())) {
                return false;
            }
            return switch (action) {
                case MODEL_CREATE, MODEL_UPDATE, MODEL_READ, MODEL_PUBLISH, MODEL_ENABLE,
                     FORM_CREATE, FORM_UPDATE, FORM_READ,
                     CATEGORY_CREATE, CATEGORY_UPDATE, CATEGORY_SORT, CATEGORY_READ,
                     INSTANCE_START, INSTANCE_READ, INSTANCE_CANCEL, INSTANCE_READ_ORG,
                     TASK_APPROVE, TASK_REJECT, TASK_SAVE_FORM, TASK_ADD_SIGN,
                     TASK_TRANSFER, TASK_RETURN, TASK_WITHDRAW,
                     DASHBOARD_READ, EVENT_READ, EVENT_RETRY -> true;
                default -> Objects.equals(actor.getIsAdmin(), 1);
            };
        };
    }
}
