package org.example.webfinalwork.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.service.UserSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 封禁用户只读：服务端拦截写请求；页面 UI 与普通用户一致，由 ban-guard.js 弹窗提示。
 */
@Component
public class BannedWriteInterceptor implements HandlerInterceptor {

    @Autowired
    private UserSessionService userSessionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        User user = userSessionService.getCurrentUser(session);
        if (!userSessionService.isBanned(user)) {
            return true;
        }

        String method = request.getMethod();
        if ("GET".equals(method) || "HEAD".equals(method) || "OPTIONS".equals(method)) {
            return true;
        }

        String uri = request.getRequestURI();
        // 封禁用户允许将通知标为已读（不产生内容写入）
        if (isNotificationReadPost(uri)) {
            return true;
        }
        // 封禁用户允许提交申诉及上传作证图片
        if (isAppealWrite(uri)) {
            return true;
        }

        if (isJsonLikeRequest(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\":false,\"message\":\""
                    + UserSessionService.BAN_MESSAGE + "\",\"data\":null}");
            return false;
        }

        response.sendRedirect(request.getHeader("Referer") != null ? request.getHeader("Referer") : "/");
        return false;
    }

    private boolean isNotificationReadPost(String uri) {
        return uri.matches("^/notifications/\\d+/read$") || "/notifications/read-all".equals(uri);
    }

    private boolean isAppealWrite(String uri) {
        return "/appeal".equals(uri)
                || uri.matches("^/board-ban-appeal/\\d+$")
                || "/upload/image".equals(uri);
    }

    private boolean isJsonLikeRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri.startsWith("/api/") || uri.startsWith("/upload/");
    }
}
