package org.example.webfinalwork.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.config.RequireAdmin;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.service.BanAppealService;
import org.example.webfinalwork.support.AdminPageHelper;
import org.example.webfinalwork.util.IpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/appeals")
@RequireAdmin
public class AdminAppealController {

    @Autowired
    private BanAppealService banAppealService;

    @Autowired
    private AdminPageHelper adminPageHelper;

    @GetMapping
    public String appealList(@RequestParam(defaultValue = "1") int page,
                             @RequestParam(required = false) String keyword,
                             @RequestParam(required = false) Integer status,
                             Model model) {
        adminPageHelper.addSidebarModel(model);
        model.addAttribute("activePage", "appeals");
        model.addAttribute("appealPage", banAppealService.findAdminPaged(page, keyword, status));
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        return "admin/appeals";
    }

    @PostMapping("/{id}/approve")
    public String approveAppeal(@PathVariable Long id,
                                @RequestParam(required = false) String adminNote,
                                HttpSession session,
                                HttpServletRequest request,
                                RedirectAttributes redirectAttributes) {
        User admin = (User) session.getAttribute("user");
        try {
            banAppealService.approve(id, admin, adminNote, IpUtil.getClientIp(request));
            redirectAttributes.addFlashAttribute("success", "已通过申诉并解封用户");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/appeals";
    }

    @PostMapping("/{id}/reject")
    public String rejectAppeal(@PathVariable Long id,
                               @RequestParam String adminNote,
                               HttpSession session,
                               HttpServletRequest request,
                               RedirectAttributes redirectAttributes) {
        User admin = (User) session.getAttribute("user");
        try {
            banAppealService.reject(id, admin, adminNote, IpUtil.getClientIp(request));
            redirectAttributes.addFlashAttribute("success", "已驳回申诉");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/appeals";
    }
}
