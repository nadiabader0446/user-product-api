package com.nadiabader.user_product_api.aspect;

import com.nadiabader.user_product_api.exception.UserNotFoundException;
import com.nadiabader.user_product_api.logging.LogCtx;
import com.nadiabader.user_product_api.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {
    private final Logger log = LoggerFactory.getLogger(this.getClass());


    @Around("execution(* com.nadiabader.user_product_api.service..*(..))")
    public Object logServiceMethods(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {

        String methodName = proceedingJoinPoint.getSignature().getName();
        String userId = LogCtx.detailsStr();
        Object[] args = proceedingJoinPoint.getArgs();



        try {
            log.info("Method={}, By userId={} | Start | args={}",
                    methodName, userId, Arrays.toString(args));

            Object result = proceedingJoinPoint.proceed();

            log.info("Method={}, By userId={} | Success | args={}",
                    methodName, userId,  Arrays.toString(args));

            return result;

        } catch (UserNotFoundException ex) {
            log.warn("Method={}, By userId={} | NotFound | msg={}",
                    methodName, userId, ex.getMessage());
            throw ex;

        } catch (Exception e) {
            log.error("Method={}, By userId={} | UnexpectedError ",
                    methodName, userId, e);
            throw e;
        }
    }

}
