package com.fyc._4bootnote.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 📋 日志切面 —— 自动记录每个接口的调用情况
 *
 * 效果：所有 Controller 方法自动打印日志，不用手动写 log.info
 */
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    /**
     * 🎯 切入点：controller 包下的所有方法
     */
    @Pointcut("execution(* com.fyc._4bootnote.controller.*.*(..))")
    public void controllerPointcut() {}

    /**
     * 🔴 前置通知：方法调用前打印请求信息
     */
    @Before("controllerPointcut()")
    public void before(JoinPoint joinPoint) {
        // 获取当前 HTTP 请求
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) return;

        HttpServletRequest request = attrs.getRequest();

        log.info("═══════════════════════════════════════════");
        log.info("🚀 [{}] {} → {}",
                request.getMethod(),
                request.getRequestURI(),
                joinPoint.getSignature().getName());
        log.info("📦 参数: {}", joinPoint.getArgs());
    }

    /**
     * 🟢 后置通知：方法正常返回后打印结果
     */
    @AfterReturning(value = "controllerPointcut()", returning = "result")
    public void afterReturning(JoinPoint joinPoint, Object result) {
        log.info("✅ 返回: {}", result);
        log.info("═══════════════════════════════════════════");
    }

    /**
     * ❌ 异常通知：方法抛出异常时打印错误
     */
    @AfterThrowing(value = "controllerPointcut()", throwing = "e")
    public void afterThrowing(JoinPoint joinPoint, Exception e) {
        log.error("❌ 异常: {} - {}", joinPoint.getSignature().getName(), e.getMessage());
        log.error("═══════════════════════════════════════════");
    }

    /**
     * 🔄 环绕通知：计算方法执行耗时
     */
    @Around("controllerPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();

        // 执行目标方法
        Object result = joinPoint.proceed();

        long elapsed = System.currentTimeMillis() - start;
        log.info("⏱ 耗时: {}ms", elapsed);

        return result;
    }
}
