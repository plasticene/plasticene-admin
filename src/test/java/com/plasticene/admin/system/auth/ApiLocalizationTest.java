package com.plasticene.admin.system.auth;

import com.plasticene.admin.system.auth.controller.AuthController;
import com.plasticene.admin.system.auth.filter.AuthFilter;
import com.plasticene.admin.system.auth.properties.AuthProperties;
import com.plasticene.admin.system.auth.service.impl.AuthServiceImpl;
import com.plasticene.admin.system.user.service.UserRoleService;
import com.plasticene.admin.system.user.service.UserService;
import com.plasticene.boot.common.exception.BizException;
import com.plasticene.boot.common.pojo.ResponseVO;
import com.plasticene.boot.flow.core.api.service.FlowQueryApi;
import com.plasticene.boot.flow.core.api.service.FlowTaskApi;
import com.plasticene.boot.flow.rest.controller.FlowTaskController;
import com.plasticene.boot.web.autoconfigure.PlasticeneWebAutoConfiguration;
import com.plasticene.boot.web.core.i18n.ResponseMessageLocalizer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.http.HttpMessageConvertersAutoConfiguration;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration;
import org.springframework.boot.autoconfigure.web.servlet.WebMvcAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.springframework.http.HttpHeaders.ACCEPT_LANGUAGE;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 验证系统管理和 FLOW 接口按请求语言返回文案。
 * @author ZFJ
 * @since 2026-11-30
 */
class ApiLocalizationTest {

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(PlasticeneWebAutoConfiguration.class,
                    JacksonAutoConfiguration.class, HttpMessageConvertersAutoConfiguration.class,
                    ValidationAutoConfiguration.class, WebMvcAutoConfiguration.class))
            .withBean(AuthController.class)
            .withBean(AuthServiceImpl.class)
            .withBean(AuthFilter.class)
            .withBean(AuthProperties.class, () -> {
                AuthProperties properties = new AuthProperties();
                properties.setSkipUrls(List.of("/auth/login", "/auth/codes", "/flow/task/return"));
                return properties;
            })
            .withBean(UserService.class, () -> mock(UserService.class))
            .withBean(UserRoleService.class, () -> mock(UserRoleService.class))
            .withBean(StringRedisTemplate.class, () -> mock(StringRedisTemplate.class))
            .withBean(FlowTaskController.class)
            .withBean(FlowTaskApi.class, () -> mock(FlowTaskApi.class))
            .withBean(FlowQueryApi.class, () -> mock(FlowQueryApi.class));

    /**
     * 验证成功响应、业务异常和字段校验按请求语言返回文案。
     */
    @Test
    void localizesSuccessBusinessErrorsAndValidation() {
        contextRunner.run(context -> {
            var mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(context.getBean(AuthFilter.class)).build();

            mvc.perform(get("/auth/codes").servletPath("/auth/codes").header(ACCEPT_LANGUAGE, "en-US"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.code").value(0))
                    .andExpect(jsonPath("$.msg").value("Success"))
                    .andExpect(jsonPath("$.messageKey").doesNotExist());

            mvc.perform(login("{\"username\":\"tester\",\"password\":\"wrong\"}")
                            .header(ACCEPT_LANGUAGE, "fr-FR, en;q=0.8, zh-CN;q=0.5"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value(400))
                    .andExpect(jsonPath("$.msg").value("Invalid username or password"));

            mvc.perform(login("{}").header(ACCEPT_LANGUAGE, "en-US"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.msg").value("Invalid request parameters"))
                    .andExpect(jsonPath("$.data.username").value("Username is required"));

            mvc.perform(login("{}").header(ACCEPT_LANGUAGE, "fr-FR"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.data.username").value("用户名不能为空"));

            mvc.perform(post("/flow/task/return").servletPath("/flow/task/return")
                            .contentType(MediaType.APPLICATION_JSON).content("{}").header(ACCEPT_LANGUAGE, "en-US"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.data.targetNodeKey").value("Return target is required"));

            doThrow(BizException.localized("flow.task.invalidReturnTarget",
                    "退回目标不是有效的已完成前序人工审批节点，请刷新后重试"))
                    .when(context.getBean(FlowTaskApi.class)).returnTask(any(), isNull());
            mvc.perform(post("/flow/task/return").servletPath("/flow/task/return")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"taskId": 1, "targetNodeKey": "previous", "comment": "Review again"}
                                    """)
                            .header(ACCEPT_LANGUAGE, "en-GB;q=0.9, zh-CN;q=0.7"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.msg")
                            .value("The return target must be a completed earlier manual approval node. Refresh and try again."));
        });
    }

    /**
     * 验证鉴权过滤器在进入 MVC 之前按请求语言写出未登录响应。
     */
    @Test
    void localizesUnauthorizedResponseBeforeMvc() {
        contextRunner.run(context -> {
            var mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(context.getBean(AuthFilter.class)).build();

            mvc.perform(get("/private").header(ACCEPT_LANGUAGE, "en-US"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value(401))
                    .andExpect(jsonPath("$.msg").value("Authentication required"))
                    .andExpect(jsonPath("$.messageKey").doesNotExist());

            mvc.perform(get("/private"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.msg").value("账号未登录"));
        });
    }

    /**
     * 验证缺少消息键时返回原始兜底文案。
     */
    @Test
    void usesFallbackForMissingMessageKey() {
        contextRunner.run(context -> {
            ResponseMessageLocalizer localizer = context.getBean(ResponseMessageLocalizer.class);
            ResponseVO<Void> response = ResponseVO.localizedFailure(400, "操作失败", "test.missing");
            assertEquals("操作失败", localizer.localize(response, Locale.US).getMsg());
        });
    }

    /**
     * 构造发送 JSON 请求体的登录请求。
     */
    private MockHttpServletRequestBuilder login(String body) {
        return post("/auth/login").servletPath("/auth/login").contentType(MediaType.APPLICATION_JSON).content(body);
    }
}
