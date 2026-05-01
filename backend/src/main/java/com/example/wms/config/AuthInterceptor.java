package com.example.wms.config;

import com.example.wms.exception.BusinessException;
import com.example.wms.util.TokenStore;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader("Authorization");
        if (!StringUtils.hasText(token)) {
            throw new BusinessException("未登录或登录已失效");
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (TokenStore.get(token) == null) {
            throw new BusinessException("登录令牌无效，请重新登录");
        }
        return true;
    }
}
