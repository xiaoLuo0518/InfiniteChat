package com.shanyangcode.infinitechat.messagingservice.conf;

import com.shanyangcode.infinitechat.messagingservice.exception.ServiceException;
import com.shanyangcode.infinitechat.messagingservice.util.annotation.PreventDuplicateSubmit;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Around;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;

/**
 * @ClassName preventDuplicateSubmitAspect
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/22 11:47
 */
@Slf4j
@Component
@Aspect
public class PreventDuplicateSubmitAspect {
    private static final String KEY_PREFIX = "prevent-duplicate-submit:";

    private final StringRedisTemplate redisTemplate;

    public PreventDuplicateSubmitAspect(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Around("@annotation(preventDuplicateSubmit)")
    public Object preventDuplicate(ProceedingJoinPoint joinPoint,
                                   PreventDuplicateSubmit preventDuplicateSubmit) throws Throwable {
        String requestIdentity = joinPoint.getSignature().toLongString()
                + Arrays.deepToString(joinPoint.getArgs());
        String key = KEY_PREFIX + DigestUtils.md5DigestAsHex(
                requestIdentity.getBytes(StandardCharsets.UTF_8));

        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(
                key,
                "1",
                Duration.ofMillis(preventDuplicateSubmit.timeout()));
        if (!Boolean.TRUE.equals(acquired)) {
            log.warn("Duplicate submission detected for method: {}", joinPoint.getSignature().toShortString());
            throw new ServiceException("请勿重复提交请求");
        }

        try {
            return joinPoint.proceed();
        } catch (Throwable throwable) {
            redisTemplate.delete(key);
            throw throwable;
        }
    }
}
