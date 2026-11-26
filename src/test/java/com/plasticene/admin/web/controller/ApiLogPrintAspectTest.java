package com.plasticene.admin.web.controller;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.plasticene.boot.web.core.anno.ApiLogIgnore;
import com.plasticene.boot.web.core.aop.ApiLogPrintAspect;
import com.plasticene.boot.web.core.prop.ApiLogProperties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证宿主的默认接口日志、总开关和类及方法忽略策略。
 * @author ZFJ
 * @since 2026-11-26
 */
class ApiLogPrintAspectTest {
    private final ApiLogProperties properties = new ApiLogProperties();
    private final Logger logger = (Logger) LoggerFactory.getLogger("ptc.api.log");
    private final ListAppender<ILoggingEvent> messages = new ListAppender<>();
    private Level originalLevel;

    @BeforeEach
    void prepare() {
        originalLevel = logger.getLevel();
        logger.setLevel(Level.INFO);
        messages.start();
        logger.addAppender(messages);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("GET", "/api/flow/model/page")));
    }

    @AfterEach
    void cleanup() {
        RequestContextHolder.resetRequestAttributes();
        logger.detachAppender(messages);
        logger.setLevel(originalLevel);
        messages.stop();
    }

    @Test
    void shouldLogUnannotatedControllerWhenEnabled() {
        properties.setEnable(true);
        PlainController controller = proxy(new PlainController(), false);
        assertEquals("visible", controller.visible());
        assertEquals(3, messages.list.size());
        assertTrue(messages.list.get(0).getFormattedMessage().contains("/api/flow/model/page"));
        assertTrue(messages.list.get(1).getFormattedMessage().contains("visible"));
    }

    @Test
    void shouldSkipLoggingWhenGlobalSwitchIsDisabled() {
        RequestContextHolder.resetRequestAttributes();
        PlainController controller = proxy(new PlainController(), false);
        assertEquals("visible", controller.visible());
        assertTrue(messages.list.isEmpty());
    }

    @Test
    void shouldIgnoreOnlyMarkedMethod() {
        properties.setEnable(true);
        PlainController controller = proxy(new PlainController(), false);
        assertEquals("hidden", controller.hidden());
        assertTrue(messages.list.isEmpty());
        assertEquals("visible", controller.visible());
        assertEquals(3, messages.list.size());
    }

    @Test
    void shouldIgnoreControllerClassAndInheritedMethods() {
        properties.setEnable(true);
        RequestContextHolder.resetRequestAttributes();
        IgnoredController controller = proxy(new IgnoredController(), false);
        assertEquals("visible", controller.visible());
        assertTrue(messages.list.isEmpty());
    }

    @Test
    void shouldFindIgnoredImplementationMethodThroughJdkProxy() {
        properties.setEnable(true);
        RequestContextHolder.resetRequestAttributes();
        Endpoint controller = proxy(new MethodIgnoredController(), true);
        assertEquals("hidden", controller.call());
        assertTrue(messages.list.isEmpty());
    }

    @Test
    void shouldFindIgnoredImplementationClassThroughJdkProxy() {
        properties.setEnable(true);
        RequestContextHolder.resetRequestAttributes();
        Endpoint controller = proxy(new ClassIgnoredController(), true);
        assertEquals("hidden", controller.call());
        assertTrue(messages.list.isEmpty());
    }

    @SuppressWarnings("unchecked")
    private <T> T proxy(T target, boolean interfaceProxy) {
        var aspect = new ApiLogPrintAspect();
        ReflectionTestUtils.setField(aspect, "apiLogProperties", properties);
        var factory = new AspectJProxyFactory(target);
        factory.setProxyTargetClass(!interfaceProxy);
        factory.addAspect(aspect);
        return (T) factory.getProxy();
    }

    /**
     * 同时提供普通及忽略日志的方法。
     * @author ZFJ
     * @since 2026-11-26
     */
    public static class PlainController {
        public String visible() {
            return "visible";
        }

        @ApiLogIgnore
        public String hidden() {
            return "hidden";
        }
    }

    /**
     * 验证类级忽略覆盖继承方法。
     * @author ZFJ
     * @since 2026-11-26
     */
    @ApiLogIgnore
    public static class IgnoredController extends PlainController {
    }

    /**
     * 验证接口代理的方法调用。
     * @author ZFJ
     * @since 2026-11-26
     */
    public interface Endpoint {
        /** 返回测试结果。 */
        String call();
    }

    /**
     * 在实现方法上忽略日志。
     * @author ZFJ
     * @since 2026-11-26
     */
    public static class MethodIgnoredController implements Endpoint {
        @ApiLogIgnore
        @Override
        public String call() {
            return "hidden";
        }
    }

    /**
     * 在实现类上忽略日志。
     * @author ZFJ
     * @since 2026-11-26
     */
    @ApiLogIgnore
    public static class ClassIgnoredController implements Endpoint {
        @Override
        public String call() {
            return "hidden";
        }
    }
}
