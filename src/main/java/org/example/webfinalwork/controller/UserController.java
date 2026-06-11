package org.example.webfinalwork.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.service.NotificationService;
import org.example.webfinalwork.service.UserService;
import org.example.webfinalwork.service.UserSessionService;
import org.example.webfinalwork.util.IpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class UserController {
    
    @Autowired
    private UserService userService;

    @Autowired
    private UserSessionService userSessionService;

    @Autowired
    private NotificationService notificationService;
    
    @GetMapping("/login")
    public String loginPage() {
        return "site/login";
    }
    
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        HttpServletRequest request,
                        Model model) {
        User user = userService.login(username, password);
        if (user != null) {
            userSessionService.setLoginUser(session, user);
            if (userSessionService.isBanned(user)) {
                notificationService.ensureBanNotification(user);
            }
            userService.logOperation(user.getId(), user.getUsername(), "LOGIN", "users",
                    user.getId(), "用户 " + user.getUsername() + " 登录成功", IpUtil.getClientIp(request));
            return "redirect:/?t=" + System.currentTimeMillis();
        }
        String attemptUser = username != null ? username.trim() : "";
        userService.logOperation(null, attemptUser.isEmpty() ? null : attemptUser, "LOGIN_FAIL", "users",
                null, "登录失败，用户名：" + (attemptUser.isEmpty() ? "(空)" : attemptUser), IpUtil.getClientIp(request));
        model.addAttribute("error", "用户名或密码错误");
        return "site/login";
    }
    
    @GetMapping("/register")
    public String registerPage() {
        return "site/register";
    }
    
    @PostMapping("/register")
    public String register(User user, Model model, HttpServletRequest request) {
        String error = userService.register(user);
        if (error == null) {
            userService.logOperation(user.getId(), user.getUsername(), "INSERT", "users",
                    user.getId(), "新用户注册：" + user.getUsername(), IpUtil.getClientIp(request));
            return "redirect:/login";
        }
        model.addAttribute("error", error);
        return "site/register";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, HttpServletRequest request) {
        User user = userSessionService.getCurrentUser(session);
        if (user != null) {
            userService.logOperation(user.getId(), user.getUsername(), "LOGOUT", "users",
                    user.getId(), "用户 " + user.getUsername() + " 退出登录", IpUtil.getClientIp(request));
        }
        session.invalidate();
        return "redirect:/?t=" + System.currentTimeMillis();
    }
}
