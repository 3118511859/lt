package com.example.lt.security.interceptor;

import com.example.lt.utils.RedisUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    private final RedisUtil redisUtil;

    public LoginInterceptor(RedisUtil redisUtil) {
        this.redisUtil = redisUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 前端在 header 传 token：token: xxxxxx
        String token = request.getHeader("token");

        if (token == null) {
            response.setStatus(401);
            return false;
        }

        // 从 Redis 获取用户名
        String username = redisUtil.get("login:" + token);
        if (username == null) {
            response.setStatus(401);
            return false;
        }

        // 存入请求域，给 Controller / Service 使用
        request.setAttribute("currentUsername", username);
        return true;
    }
}