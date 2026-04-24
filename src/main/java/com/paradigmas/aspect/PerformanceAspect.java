package com.paradigmas.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PerformanceAspect {

    @Autowired
    private AspectEventRecorder recorder;

    @Around("execution(* com.paradigmas.service.GreetingService.performComplexTask(..))")
    public Object measureTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();

        Object result = joinPoint.proceed();

        long executionTime = System.currentTimeMillis() - start;

        String method = joinPoint.getSignature().getName();
        System.out.println(">>> AOP TIMER: El método [" + method +
                "] tardó " + executionTime + "ms en completarse.");
        recorder.record("@Around", method,
                "PerformanceAspect midió: " + executionTime + "ms");

        return result;
    }
}
