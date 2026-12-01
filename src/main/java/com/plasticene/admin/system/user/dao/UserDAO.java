package com.plasticene.admin.system.user.dao;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.plasticene.admin.system.user.entity.User;
import com.plasticene.boot.mybatis.core.mapper.BaseMapperX;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户
 *
 * @author ZFJ
 * @since 2025-12-10
 */
public interface UserDAO extends BaseMapperX<User> {

    /**
     * 批量查询指定组织的用户昵称，包含停用用户。
     * @param orgId 组织 ID
     * @param userIds 待查询的用户 ID，可包含空值或重复项
     * @return 按用户 ID 索引的昵称
     */
    default Map<Long, String> getNicknameMap(Long orgId, List<Long> userIds) {
        List<Long> ids = userIds.stream().filter(Objects::nonNull).distinct().toList();
        if (orgId == null || ids.isEmpty()) {
            return Map.of();
        }
        return selectList(Wrappers.<User>lambdaQuery()
                        .select(User::getId, User::getNickname)
                        .eq(User::getOrgId, orgId)
                        .in(User::getId, ids))
                .stream().collect(Collectors.toMap(User::getId, User::getNickname));
    }
}
