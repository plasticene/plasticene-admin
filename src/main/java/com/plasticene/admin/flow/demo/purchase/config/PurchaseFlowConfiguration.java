package com.plasticene.admin.flow.demo.purchase.config;

import com.plasticene.admin.flow.demo.purchase.service.PurchaseApplyService;
import com.plasticene.boot.flow.core.api.service.FlowBusinessApprovalApi;
import com.plasticene.boot.flow.core.api.spi.FlowBusinessApproval;
import com.plasticene.boot.flow.core.api.spi.FlowBusinessVariableProvider;
import com.plasticene.boot.flow.core.model.FlowVariableSchema;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 注册采购审批并提供启动初始化和审批变量契约。
 * @author ZFJ
 * @since 2026-11-26
 */
@Configuration(proxyBeanMethods = false)
public class PurchaseFlowConfiguration {
    private static final Logger LOG = LoggerFactory.getLogger(PurchaseFlowConfiguration.class);

    @Value(PurchaseApplyService.PROCESS_CODE_PROPERTY)
    private String processCode = PurchaseApplyService.PROCESS_CODE;

    /** 声明采购审批的流程编码和默认分类。 */
    @Bean
    public FlowBusinessApproval purchaseBusinessApproval() {
        return new FlowBusinessApproval(processCode, "采购申请审批", PurchaseApplyService.CATEGORY, "采购");
    }

    /** 使用部署提供的公司及首批管理员，在启动时幂等补齐采购模型。 */
    @Bean
    public ApplicationRunner purchaseApprovalInitializer(FlowBusinessApprovalApi approvals,
            @Value("${ptc.admin.purchase.approval.org-id:0}") Long orgId,
            @Value("${ptc.admin.purchase.approval.manager-user-ids:}") List<Long> managerIds) {
        return args -> {
            if (orgId <= 0) {
                LOG.warn("采购审批自动初始化缺少组织 ID，请配置 ptc.admin.purchase.approval.org-id");
                return;
            }
            for (var result : approvals.initialize(orgId, List.of(processCode), managerIds)) {
                switch (result.status()) {
                    case CREATED, REUSED -> LOG.info("采购审批初始化，组织={}，流程={}，结果={}，模型 ID={}",
                            orgId, result.code(), result.status(), result.detail());
                    case CONFLICT, FAILED -> LOG.warn("采购审批初始化，组织={}，流程={}，结果={}，原因={}",
                            orgId, result.code(), result.status(), result.detail());
                }
            }
        };
    }

    /** 仅为采购流程提供业务变量，其他流程沿用引擎默认契约。 */
    @Bean
    public FlowBusinessVariableProvider flowBusinessVariableProvider() {
        return (orgId, code) -> {
            if (!processCode.equals(code)) {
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
