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

@Component
public class BoardOwnerInterceptor implements HandlerInterceptor {

    @Autowired
    private UserSessionService userSessionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        boolean required = handlerMethod.hasMethodAnnotation(RequireBoardOwner.class)
                || handlerMethod.getBeanType().isAnnotationPresent(RequireBoardOwner.class);
        if (!required) {
            return true;
        }
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect("/login");
            return false;
        }
        User user = userSessionService.refreshAndValidate(session);
        if (user == null) {
            response.sendRedirect("/login");
            return false;
        }
        if (!"BOARD_OWNER".equals(user.getRole())) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().write("<h3>权限不足！需要板块主角色。</h3>");
            return false;
        }
        return true;
    }
}
