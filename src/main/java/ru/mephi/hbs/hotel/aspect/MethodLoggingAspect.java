package ru.mephi.hbs.hotel.aspect;

import jakarta.annotation.Nonnull;
import org.aspectj.lang.ProceedingJoinPoint;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;

import java.util.concurrent.TimeUnit;

public interface MethodLoggingAspect {

    Object log(@Nonnull ProceedingJoinPoint joinPoint) throws Throwable;

    static Object logMethod(
            @Nonnull ProceedingJoinPoint joinPoint,
            @NonNull Logger logger,
            String layer
    ) throws Throwable {
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        long startTime = System.nanoTime();

        logger.info("{} method started: {}.{}", layer, className, methodName);

        try {
            Object result = joinPoint.proceed();

            long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime);
            logger.info("{} method completed: {}.{} ({} ms)", layer, className, methodName, durationMs);

            return result;
        } catch (Throwable throwable) {
            long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime);
            logger.error("{} method failed: {}.{} ({} ms)", layer, className, methodName, durationMs, throwable);
            throw throwable;
        }
    }

}
