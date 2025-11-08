package com.example.account_service.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class CacheAspect {

    private final CacheManager cacheManager;

    public CacheAspect(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    // Automatically cache methods like getXxxById(Long id)
    @Around("execution(* com.example..*Service.get*ById(..))")
    public Object cacheAround(ProceedingJoinPoint joinPoint) throws Throwable {
        Object id = joinPoint.getArgs()[0]; // assume first arg is ID
        String cacheName = joinPoint.getSignature().getDeclaringType().getSimpleName();

        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            Object cachedValue = cache.get(id, Object.class);
            if (cachedValue != null) {
                return cachedValue;  // return cached value
            }
        }

        Object result = joinPoint.proceed();
        if (cache != null && result != null) {
            cache.put(id, result);  // store in Redis
        }

        return result;
    }
}

