package com.project.ecommerce.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class LoggingAspect {
//    private static final Logger LOGGER= LoggerFactory.getLogger(LoggingAspect.class);

    @Before("execution(* com.project.ecommerce.service.*.*(..))")
    public void callMethod(JoinPoint joinPoint){
        log.info("Method called: "+joinPoint.getSignature().getName());
    }

    @AfterThrowing("execution(* com.project.ecommerce.service.*.*(..))")
    public void throwingException(JoinPoint joinPoint){
        log.info("Exception thrown: "+joinPoint.getSignature().getName());
    }

}
