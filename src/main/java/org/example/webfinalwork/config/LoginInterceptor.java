package org.example.webfinalwork.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.service.UserSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 统一登录拦截：处理 @RequireLogin 标记的接口
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private UserSessionService userSessionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        boolean requireLogin = handlerMethod.hasMethodAnnotation(RequireLogin.class)
                || handlerMethod.getBeanType().isAnnotationPresent(RequireLogin.class);
        if (!requireLogin) {
            return true;
        }

        HttpSession session = request.getSession(false);
        User user = userSessionService.refreshAndValidate(session);
        if (user != null) {
            return true;
        }

        if (isJsonLikeRequest(request)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            if (request.getRequestURI().startsWith("/upload/")) {
                response.getWriter().write("{\"errno\":1,\"message\":\"请先登录后再上传图片\"}");
            } else {
                response.getWriter().write("{\"success\":false,\"message\":\"请先登录\",\"data\":null}");
            }
            return false;
        }

        response.sendRedirect("/login");
        return false;
    }

    private boolean isJsonLikeRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri.startsWith("/api/") || uri.startsWith("/upload/");
    }
}
