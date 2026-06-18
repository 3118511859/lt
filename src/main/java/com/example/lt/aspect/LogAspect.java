package com.example.lt.aspect;

import com.example.lt.annotation.Log;
import com.example.lt.entity.OperateLog;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@Aspect
@Component
public class LogAspect {
    private static final Logger operateLog = LoggerFactory.getLogger("OPERATE_LOG");
    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    private final ObjectMapper objectMapper;

    public LogAspect(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Around("@annotation(com.example.lt.annotation.Log)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        MethodSignature signature = (MethodSignature) point.getSignature();
        Log logAnnotation = signature.getMethod().getAnnotation(Log.class);

        OperateLog logEntity = new OperateLog();
        logEntity.setModule(logAnnotation.module());
        logEntity.setDescription(logAnnotation.description());
        logEntity.setRequestMethod(request.getMethod());
        logEntity.setUrl(request.getRequestURI());
        logEntity.setIp(getIpAddress(request));
        logEntity.setOperateTime(LocalDateTime.now());

        // 处理请求参数
        Object[] args = point.getArgs();
        String paramsStr;
        try {
            paramsStr = objectMapper.writeValueAsString(args);
        } catch (Exception e) {
            log.error("参数序列化失败", e);
            paramsStr = "参数序列化失败";
        }
        logEntity.setParams(paramsStr);

        // 执行目标方法
        Object result = point.proceed();

        // 处理返回值
        String resultStr;
        try {
            resultStr = objectMapper.writeValueAsString(result);
        } catch (Exception e) {
            resultStr = "返回值序列化失败";
        }
        logEntity.setResult(resultStr);

        // 耗时
        long cost = System.currentTimeMillis() - startTime;
        logEntity.setCostTime(cost);

        // 输出日志（必须调用 toString()）
        operateLog.info(logEntity.toString());

        return result;
    }

    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip.split(",")[0].trim();
    }
}