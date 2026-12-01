package com.plasticene.admin.system.auth.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author ZFJ
 * @since 2025/12/11
 */
@Component
@ConfigurationProperties(prefix = "auth")
@Data
public class AuthProperties {
    /**
     * token过期时间, 单位分钟， 默认2小时
     */
    private Integer tokenExpireTime = 120;

    /**
     * 忽略认证的url
     */
    private List<String> skipUrls = new ArrayList<>();

    /**
     * 是否续期
     */
    private boolean renew = true;

    /**
     * 续期比例，默认是过期时间的0.3
     */
    private BigDecimal renewRate = BigDecimal.valueOf(0.3);
}
