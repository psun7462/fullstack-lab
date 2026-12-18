package com.lab.auth;

import com.lab.common.BizException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** 在进入 Controller 之前执行：校验 JWT，把 userId 放进 request */
@Component
public class AuthInterceptor implements HandlerInterceptor {
    public static final String USER_ID = "userId";
    private final JwtUtil jwtUtil;

    public AuthInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) return true; // CORS 预检
        String auth = req.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            throw new BizException(401, "未登录");
        }
        try {
            req.setAttribute(USER_ID, jwtUtil.parseUserId(auth.substring(7)));
            return true;
        } catch (Exception e) {
            throw new BizException(401, "token 无效或已过期");
        }
    }
}
