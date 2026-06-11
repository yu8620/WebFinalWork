package org.example.webfinalwork.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.config.RequireAdmin;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.service.AdminService;
import org.example.webfinalwork.service.UserAdminService;
import org.example.webfinalwork.support.AdminPageHelper;
import org.example.webfinalwork.util.IpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
@RequireAdmin
public class AdminUserController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserAdminService userAdminService;

    @Autowired
    private AdminPageHelper adminPageHelper;

    @GetMapping
    public String userList(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(required = false) String keyword,
                           @RequestParam(required = false) String role,
                           @RequestParam(required = false) Integer status,
                           Model model) {
        adminPageHelper.addSidebarModel(model);
        model.addAttribute("activePage", "users");
        model.addAttribute("userPage", adminService.findUsersPaged(page, keyword, role, status));
        adminPageHelper.addFilterModel(model, keyword, role, status, null, null, null, null);
        return "admin/users";
    }

    @PostMapping("/{id}/toggle")
    public String toggleUserStatus(@PathVariable Long id, HttpSession session, HttpServletRequest request,
                                   RedirectAttributes redirectAttributes) {
        User admin = (User) session.getAttribute("user");
        try {
            userAdminService.toggleBan(admin, id, IpUtil.getClientIp(request));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/points")
    public String updatePoints(@PathVariable Long id, @RequestParam Integer points,
                               HttpSession session, HttpServletRequest request,
                               RedirectAttributes redirectAttributes) {
        User admin = (User) session.getAttribute("user");
        try {
            userAdminService.updatePoints(admin, id, points, IpUtil.getClientIp(request));
            redirectAttributes.addFlashAttribute("success", "积分已更新");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
