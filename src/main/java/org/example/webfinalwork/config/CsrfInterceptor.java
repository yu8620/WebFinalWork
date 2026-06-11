package org.example.webfinalwork.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.service.UserSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 表单 POST 的 CSRF 校验（API 请求与登录/注册除外）
 */
@Component
public class CsrfInterceptor implements HandlerInterceptor {

    @Autowired
    private UserSessionService userSessionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String uri = request.getRequestURI();
        if (uri.startsWith("/api/") || uri.startsWith("/upload/")
                || "/login".equals(uri) || "/register".equals(uri)) {
            return true;
        }

        HttpSession session = request.getSession(false);
        if (session == null || userSessionService.getCsrfToken(session) == null) {
            return true;
        }

        String token = request.getParameter("_csrf");
        if (userSessionService.validateCsrf(session, token)) {
            return true;
        }

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write("<h3>请求无效，请刷新页面后重试。</h3>");
        return false;
    }
}
