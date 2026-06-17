package com.example.departmentemployee.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Locale;

@Aspect
@Component
public class LoggingAspect {
    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    @Around("within(com.example.departmentemployee.controller..*) || within(com.example.departmentemployee.service..*)")
    public Object logControllerAndService(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String className = signature.getDeclaringType().getSimpleName();
        String methodName = signature.getName();
        String[] parameterNames = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();

        log.info("START {}.{} args={}", className, methodName, maskArgs(parameterNames, args));
        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - start;
            log.info("END {}.{} durationMs={} result={}", className, methodName, duration, maskValue(result));
            return result;
        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - start;
            log.error("ERROR {}.{} durationMs={} message={}", className, methodName, duration, ex.getMessage(), ex);
            throw ex;
        }
    }

    private String maskArgs(String[] names, Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < args.length; i++) {
            String name = names != null && i < names.length ? names[i] : "arg" + i;
            builder.append(name).append("=");
            if (isSensitive(name)) {
                builder.append("***");
            } else {
                builder.append(maskValue(args[i]));
            }
            if (i < args.length - 1) {
                builder.append(", ");
            }
        }
        builder.append("]");
        return builder.toString();
    }

    private Object maskValue(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value);
        String lower = text.toLowerCase(Locale.ROOT);
        if (lower.contains("password") || lower.contains("accesstoken") || lower.contains("authorization") || lower.contains("bearer ")) {
            return "***";
        }
        if (text.length() > 1000) {
            return text.substring(0, 1000) + "...";
        }
        return text;
    }

    private boolean isSensitive(String name) {
        if (name == null) {
            return false;
        }
        return Arrays.asList("password", "token", "authorization", "authorizationHeader", "accessToken")
                .contains(name.toLowerCase(Locale.ROOT));
    }
}
