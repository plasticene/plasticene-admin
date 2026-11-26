package com.plasticene.admin.flow.demo.purchase.dao;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.plasticene.admin.flow.demo.purchase.entity.PurchaseApply;
import com.plasticene.admin.flow.demo.purchase.model.param.PurchaseApplyParam;
import com.plasticene.boot.common.pojo.PageQuery;
import com.plasticene.boot.common.pojo.PageResult;
import com.plasticene.boot.flow.core.model.enums.FlowInstanceStatusEnum;
import com.plasticene.boot.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

/**
 * 基于项目 MyBatis-Plus 扩展读写采购申请，保留提交幂等和行锁语义。
 * @author ZFJ
 * @since 2026-11-26
 */
public interface PurchaseApplyMapper extends BaseMapperX<PurchaseApply> {
    /** 插入申请；重复请求不覆盖已保存数据，由后续加锁查询判定结果。 */
    @Insert("""
            INSERT INTO purchase_apply
                (org_id, request_no, title, description, amount, category, purposes, urgent,
                 expected_date, status, created_by, created_time)
            VALUES (#{orgId}, #{param.requestNo}, #{param.title}, #{param.description}, #{param.amount},
                    #{param.category},
                    #{param.purposes,typeHandler=com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler},
                    #{param.urgent}, #{param.expectedDate}, 0, #{userId}, CURRENT_TIMESTAMP)
            ON DUPLICATE KEY UPDATE id = id
            """)
    void insertIfAbsent(@Param("param") PurchaseApplyParam param, @Param("orgId") Long orgId,
                        @Param("userId") Long userId);

    /** 锁定同一组织内的提交请求，串行处理并发重试。 */
    default PurchaseApply lockByRequest(Long orgId, String requestNo) {
        return selectOne(Wrappers.<PurchaseApply>lambdaQuery()
                .eq(PurchaseApply::getOrgId, orgId).eq(PurchaseApply::getRequestNo, requestNo)
                .last("FOR UPDATE"));
    }

    /** 根据组织和申请 ID 查询单据，事件处理时可加行锁。 */
    default PurchaseApply find(Long orgId, Long id, boolean lock) {
        return selectOne(Wrappers.<PurchaseApply>lambdaQuery()
                .eq(PurchaseApply::getOrgId, orgId).eq(PurchaseApply::getId, id)
                .last(lock, "FOR UPDATE"));
    }

    /** 关联新建的流程实例，保留回调负责更新的审批状态。 */
    default void bindInstance(Long orgId, Long id, Long instanceId) {
        update(null, Wrappers.<PurchaseApply>lambdaUpdate()
                .set(PurchaseApply::getInstanceId, instanceId)
                .eq(PurchaseApply::getOrgId, orgId).eq(PurchaseApply::getId, id)
                .isNull(PurchaseApply::getInstanceId));
    }

    /** 只允许从审批中进入终态，返回实际更新行数。 */
    default int finish(Long orgId, Long id, Long instanceId, Integer status) {
        return update(null, Wrappers.<PurchaseApply>lambdaUpdate()
                .set(PurchaseApply::getStatus, status)
                .eq(PurchaseApply::getOrgId, orgId).eq(PurchaseApply::getId, id)
                .eq(PurchaseApply::getInstanceId, instanceId)
                .eq(PurchaseApply::getStatus, FlowInstanceStatusEnum.RUNNING.getCode()));
    }

    /** 使用项目分页能力查询指定组织内当前申请人的采购单。 */
    default PageResult<PurchaseApply> page(PageQuery query, Long orgId, Long userId) {
        return selectPage(query, Wrappers.<PurchaseApply>lambdaQuery()
                .eq(PurchaseApply::getOrgId, orgId).eq(PurchaseApply::getCreatedBy, userId)
                .orderByDesc(PurchaseApply::getCreatedTime, PurchaseApply::getId));
    }
}
