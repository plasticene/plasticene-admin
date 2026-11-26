package com.plasticene.admin.system.user.model.query;

import com.plasticene.boot.common.pojo.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
* <p>
* 用户
* </p>
*
* @author ZFJ
* @since 2025-12-10
*/
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户")
public class UserQuery extends PageQuery {
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "昵称")
    private String nickname;
    @Schema(description = "手机号")
    private String mobile;
    @Schema(description = "状态  0：禁用  1：启用")
    private Integer status;
    @Schema(description = "部门id")
    private Long deptId;
}
