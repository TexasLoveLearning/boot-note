package com.fyc._4bootnote.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * ⏱ 性能监控切面 —— 自动记录慢请求
 *
 * 阈值：超过 1000ms 的请求记警告日志
 */
@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    // 慢请求阈值（毫秒）
    private static final long SLOW_THRESHOLD = 1000;

    /**
     * 🎯 切入点：controller 和 service 包下的所有方法
     */
    @Pointcut("execution(* com.fyc._4bootnote.controller.*.*(..))")
    public void controllerPointcut() {}

    @Pointcut("execution(* com.fyc._4bootnote.mapper.*.*(..))")
    public void mapperPointcut() {}

    /**
     * 🔄 环绕通知：监控方法执行时间
     */
    @Around("controllerPointcut() || mapperPointcut()")
    public Object monitorPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();

        Object result = joinPoint.proceed();

        long elapsed = System.nanoTime() - start;
        long elapsedMs = elapsed / 1_000_000;

        // 超过阈值 → 告警
        if (elapsedMs > SLOW_THRESHOLD) {
            log.warn("🐢 慢请求告警！[{}.{}()] 耗时 {}ms ⚠️",
                    joinPoint.getTarget().getClass().getSimpleName(),
                    joinPoint.getSignature().getName(),
                    elapsedMs);
        }

        return result;
    }
}
