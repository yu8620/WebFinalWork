package org.example.webfinalwork.config;

import jakarta.servlet.http.HttpServletRequest;
import org.example.webfinalwork.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理：API 返回 JSON，页面请求返回错误页
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(IllegalArgumentException.class)
    public Object handleBadRequest(IllegalArgumentException e, HttpServletRequest request, Model model) {
        if (isApiRequest(request)) {
            return apiFail(400, e.getMessage());
        }
        model.addAttribute("error", e.getMessage());
        return "site/error";
    }

    @ExceptionHandler(DataAccessException.class)
    public Object handleDataAccess(DataAccessException e, HttpServletRequest request, Model model) {
        log.error("Database error: {}", e.getMessage(), e);
        String msg = "数据库操作失败，请确认已执行最新迁移脚本（见 docs/数据库/迁移/，含 18-封禁申诉.sql）";
        if (e.getMessage() != null && !e.getMessage().isBlank()) {
            msg += "。详情：" + e.getMostSpecificCause().getMessage();
        }
        if (isApiRequest(request)) {
            return apiFail(500, msg);
        }
        model.addAttribute("error", msg);
        return "site/error";
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public Object handleNoHandler(NoHandlerFoundException e, HttpServletRequest request, Model model) {
        if ("/favicon.ico".equals(request.getRequestURI())) {
            return ResponseEntity.noContent().build();
        }
        if (isApiRequest(request)) {
            return apiFail(404, "接口不存在");
        }
        model.addAttribute("error", "页面不存在");
        return "site/error";
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public Object handleNotFound(NoResourceFoundException e, HttpServletRequest request, Model model) {
        if ("/favicon.ico".equals(request.getRequestURI())) {
            return ResponseEntity.noContent().build();
        }
        if (isApiRequest(request)) {
            return apiFail(404, "资源不存在");
        }
        model.addAttribute("error", "页面不存在");
        return "site/error";
    }

    @ExceptionHandler(Exception.class)
    public Object handleGeneral(Exception e, HttpServletRequest request, Model model) {
        log.error("Unhandled exception: {}", e.getMessage(), e);
        if (isApiRequest(request)) {
            return apiFail(500, "服务器内部错误，请稍后重试");
        }
        model.addAttribute("error", "服务器内部错误，请稍后重试");
        return "site/error";
    }

    private ResponseEntity<Result<Void>> apiFail(int status, String message) {
        return ResponseEntity.status(status).body(Result.fail(message));
    }

    private boolean isApiRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri != null && (uri.startsWith("/api/") || uri.contains("/api/"));
    }
}
