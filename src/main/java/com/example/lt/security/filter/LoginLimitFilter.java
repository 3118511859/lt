package com.example.lt.security.filter;

import com.example.lt.common.Result;
import com.example.lt.utils.IpUtils;
import com.example.lt.utils.RedisUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class LoginLimitFilter extends OncePerRequestFilter {

    private final RedisUtil redisUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final IpUtils ipUtils;
    // -------------------------- 两套限流 --------------------------
    // 1. 全局登录限流：不管成功失败，防刷接口
    @Value("${login.limit.global.max-count:20}")
    private int globalMaxCount;
    @Value("${login.limit.global.time-window:60}")
    private int globalTimeWindow;

    // 2. 密码错误限流：防暴力破解（登录成功会清空）
    @Value("${login.limit.error.max-count:5}")
    private int errorMaxCount;
    @Value("${login.limit.error.time-window:60}")
    private int errorTimeWindow;

    public LoginLimitFilter(RedisUtil redisUtil, IpUtils ipUtils) {
        this.redisUtil = redisUtil;
        this.ipUtils = ipUtils;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String requestURI = request.getRequestURI();
        if (!"/login".equals(requestURI)) {
            filterChain.doFilter(request, response);
            return;
        }
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            // 1. 提取 Token
            String token = authHeader.substring(7);
        String redisTokenKey = "login:token:" + token;
        if (redisUtil.hasKey(redisTokenKey)) {
            // Token 在 Redis 中，确实已登录，直接返回
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(
                    Result.success("已登录，无需重复登录")
            ));
            return;
        }
        // Token 不在 Redis（过期/其他地方登录失效），继续走登录流程
    }

        String ip = ipUtils.getIpAddr(request);
        String globalKey = "login:limit:global:" + ip;  // 全局限流 Key
        String errorKey = "login:limit:error:" + ip;    // 错误限流 Key

        // ==================== 1. 先拦截：检查两个限流 ====================
        // 检查全局限流
        String globalCountStr = redisUtil.get(globalKey);
        int globalCount = globalCountStr == null ? 0 : Integer.parseInt(globalCountStr);
        if (globalCount >= globalMaxCount) {
            writeLimitResponse(response, "登录请求过于频繁，请60秒后再试");
            return;
        }

        // 检查密码错误限流
        String errorCountStr = redisUtil.get(errorKey);
        int errorCount = errorCountStr == null ? 0 : Integer.parseInt(errorCountStr);
        if (errorCount >= errorMaxCount) {
            writeLimitResponse(response, "密码错误次数过多，请60秒后再试");
            return;
        }

        // ==================== 2. 全局计数 +1（不管成功失败） ====================
        redisUtil.set(globalKey, String.valueOf(globalCount + 1), globalTimeWindow);
        System.out.println("🌐 登录全局限流: " + (globalCount + 1) + "/" + globalMaxCount + ", IP: " + ip);

        // 放行，登录成功/失败的计数在 Service 层处理
        filterChain.doFilter(request, response);
    }

    private void writeLimitResponse(HttpServletResponse response, String msg) throws IOException {
        response.setStatus(429);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(msg)));
    }


}