package org.example.webfinalwork.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.service.UserSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 对已登录 Session 做轻量刷新（同步封禁状态等），封禁用户保持登录只读。
 */
@Component
public class SessionRefreshInterceptor implements HandlerInterceptor {

    @Autowired
    private UserSessionService userSessionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) {
        HttpSession session = request.getSession(false);
        if (session != null && userSessionService.getCurrentUser(session) != null) {
            userSessionService.refreshAndValidate(session);
        }
        return true;
    }
}
