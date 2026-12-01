package ru.mephi.hbs.hotel.aspect.impl;

import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import ru.mephi.hbs.hotel.aspect.MethodLoggingAspect;

@Slf4j
@Aspect
@Component
public class RepositoryLoggingAspect implements MethodLoggingAspect {

    @Override
    @Around("within(ru.mephi.hbs.hotel.repository..*)")
    public Object log(@Nonnull ProceedingJoinPoint joinPoint) throws Throwable {
        return MethodLoggingAspect.logMethod(joinPoint, log, "Repository");
    }

}
