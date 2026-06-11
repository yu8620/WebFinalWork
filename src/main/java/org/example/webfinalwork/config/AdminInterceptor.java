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
 * 管理员权限拦截器
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Autowired
    private UserSessionService userSessionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, 
                             Object handler) throws Exception {
        
        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            
            // 检查方法或类上是否有 @RequireAdmin 注解
            boolean hasAnnotation = handlerMethod.hasMethodAnnotation(RequireAdmin.class) 
                    || handlerMethod.getBeanType().isAnnotationPresent(RequireAdmin.class);
            
            if (hasAnnotation) {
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
                if (!"ADMIN".equals(user.getRole())) {
                    response.setContentType("text/html;charset=UTF-8");
                    response.getWriter().write("<h3>权限不足！需要管理员角色。</h3>");
                    return false;
                }
            }
        }
        return true;
    }
}