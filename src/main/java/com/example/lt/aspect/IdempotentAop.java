package com.example.lt.aspect;

import com.example.lt.annotation.Idempotent;
import com.example.lt.security.exception.BusinessException;
import com.example.lt.utils.RedisUtil;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.UUID;

@Aspect
@Component
public class IdempotentAop {

    private static final String PREFIX = "idempotent:token:";
    private final RedisUtil redisUtil;

    public IdempotentAop(RedisUtil redisUtil) {
        this.redisUtil = redisUtil;
    }

    /**
     * 前置校验：接口执行前校验幂等Token
     */
    @Before("@annotation(idempotent)")
    public void before(JoinPoint point, Idempotent idempotent) {
        // 获取当前 request
        RequestAttributes ra = RequestContextHolder.getRequestAttributes();
        ServletRequestAttributes sra = (ServletRequestAttributes) ra;
        HttpServletRequest request = sra.getRequest();

        // 从请求头获取幂等Token
        String token = request.getHeader("Idempotent-Token");
        if (!StringUtils.hasText(token)) {
            throw new BusinessException(400,"幂等令牌不能为空");
        }

        String key = PREFIX + token;
        // 判断 token 是否存在
        if (!redisUtil.hasKey(key)) {
            throw new BusinessException(idempotent.msg());
        }
        // 校验通过立即删除，保证一次性使用
        redisUtil.delete(key);
    }

    /**
     * 生成幂等Token（单独接口调用）
     */
    public String createToken(int expireSecond) {
        String token = UUID.randomUUID().toString().replace("-", "");
        String key = PREFIX + token;
        redisUtil.set(key, "1", expireSecond);
        return token;
    }
}