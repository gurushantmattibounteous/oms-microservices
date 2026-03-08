package com.oms.order.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ExecutionTimeAspect {

    private static final Logger log = LoggerFactory.getLogger(ExecutionTimeAspect.class);

    // Applies to ALL methods in controller and service packages
    @Around("execution(* com.oms.auth.controller..*(..)) || " +
            "execution(* com.oms.auth.service..*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().toShortString();

        try {
            Object result = joinPoint.proceed(); // actually run the real method
            long duration = System.currentTimeMillis() - start;
            log.info("[AOP] {} completed in {}ms", methodName, duration);
            return result;

        } catch (Exception ex) {
            long duration = System.currentTimeMillis() - start;
            log.error("[AOP] {} FAILED in {}ms | error: {}", methodName, duration, ex.getMessage());
            throw ex;
        }
    }
}