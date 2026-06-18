package com.example.lt.security.filter;

import com.example.lt.common.Result;
import com.example.lt.dto.LoginUserDTO;
import com.example.lt.utils.JwtUtil;
import com.example.lt.utils.RedisUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final RedisUtil redisUtil;
    private final ObjectMapper objectMapper;

    // ✅ 修正参数名
    public JwtAuthenticationFilter(JwtUtil jwtUtil, RedisUtil redisUtil, ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.redisUtil = redisUtil;
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        if (path.equals("/login") || path.equals("/register")) {
            filterChain.doFilter(request, response);
            return;
        }
        // 设置响应编码，避免中文乱码
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        // 1. 从请求头获取 token
        String token = request.getHeader("token");

        // 2. token 为空或空字符串，直接放行
        if (token == null || token.trim().isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 3. 解析 token（能解析说明签名合法）
            Claims claims = jwtUtil.parseToken(token);
            String userId = claims.get("id").toString();

            // 4. 检查 Redis 登录状态（存在=已登录）
            String redisTokenKey = "login:token:" + token;
            if (redisUtil.get(redisTokenKey) == null) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write(objectMapper.writeValueAsString(Result.error("登录已失效")));
                return;
            }

            // 5. 校验 token 是否过期（双重校验）
            if (jwtUtil.isExpired(token)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write(objectMapper.writeValueAsString(Result.error("登录已过期")));
                return;
            }

            // 6. 从 Redis 拿完整用户信息
            String userInfoKey = "user:info:" + userId;
            String userInfoJson = redisUtil.get(userInfoKey);

            // ，避免反序列化空指针
            if (userInfoJson == null) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write(objectMapper.writeValueAsString(Result.error("登录已失效")));
                return;
            }

            LoginUserDTO loginUser = objectMapper.readValue(userInfoJson, LoginUserDTO.class);

            // 7. 无认证信息时，把完整用户对象放进 SecurityContext
            if (loginUser != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }

        } catch (Exception e) {
            // 所有异常统一返回 token 无效
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write(objectMapper.writeValueAsString(Result.error("token无效")));
            return;
        }

        // 8. 全部校验通过，放行
        filterChain.doFilter(request, response);
    }
}