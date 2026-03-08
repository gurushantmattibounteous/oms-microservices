package com.oms.order.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class RequestLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingAspect.class);

    // Fires BEFORE every controller method runs
    @Before("execution(* com.oms.auth.controller..*(..))")
    public void logRequest(JoinPoint joinPoint) {
        log.info("[AOP REQUEST] Method: {} | Args: {}",
                joinPoint.getSignature().getName(),
                Arrays.toString(joinPoint.getArgs()));
    }

    // Fires AFTER a controller method returns successfully
    @AfterReturning(
            pointcut = "execution(* com.oms.auth.controller..*(..))",
            returning = "result")
    public void logResponse(JoinPoint joinPoint, Object result) {
        log.info("[AOP RESPONSE] Method: {} | Result: {}",
                joinPoint.getSignature().getName(),
                result != null ? result.toString() : "null");
    }

    // Fires when a controller method throws an exception
    @AfterThrowing(
            pointcut = "execution(* com.oms.auth.controller..*(..))",
            throwing = "ex")
    public void logException(JoinPoint joinPoint, Exception ex) {
        log.error("[AOP EXCEPTION] Method: {} | Error: {}",
                joinPoint.getSignature().getName(),
                ex.getMessage());
    }
}