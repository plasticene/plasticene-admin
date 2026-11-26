package com.plasticene.admin.flow.demo.purchase.config;

import com.plasticene.admin.flow.demo.purchase.service.PurchaseApplyService;
import com.plasticene.boot.flow.core.api.spi.FlowBusinessVariableProvider;
import com.plasticene.boot.flow.core.model.FlowVariableSchema;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 提供采购审批在模型设计和发布时使用的变量契约。
 * @author ZFJ
 * @since 2026-11-26
 */
@Configuration(proxyBeanMethods = false)
public class PurchaseFlowConfiguration {
    /** 仅为采购流程提供业务变量，其他流程沿用引擎默认契约。 */
    @Bean
    public FlowBusinessVariableProvider flowBusinessVariableProvider() {
        return (orgId, code) -> {
            if (!PurchaseApplyService.PROCESS_CODE.equals(code)) {
                return null;
            }
            var schema = new FlowVariableSchema();
            schema.setFields(List.of(
                    field("amount", "采购金额", 1, null),
                    field("category", "采购类别", 0, List.of(
                            Map.of("label", "办公用品", "value", "office"),
                            Map.of("label", "电子设备", "value", "electronics"),
                            Map.of("label", "其他", "value", "other"))),
                    field("urgent", "是否紧急", 1, List.of(
                            Map.of("label", "否", "value", 0),
                            Map.of("label", "是", "value", 1)))));
            return schema;
        };
    }

    private FlowVariableSchema.Field field(String name, String title, int type,
                                           List<Map<String, Object>> options) {
        var field = new FlowVariableSchema.Field();
        field.setField(name);
        field.setTitle(title);
        field.setType(type);
        field.setRequired(!"urgent".equals(name));
        field.setOptions(options);
        field.setAllowInList(!"urgent".equals(name));
        return field;
    }
}
