package org.example.webfinalwork.controller;

import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.config.RequireLogin;
import org.example.webfinalwork.entity.BanAppeal;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.service.BanAppealService;
import org.example.webfinalwork.service.UserSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/appeal")
@RequireLogin
public class AppealController {

    @Autowired
    private BanAppealService banAppealService;

    @Autowired
    private UserSessionService userSessionService;

    @GetMapping
    public String appealPage(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        User user = userSessionService.getCurrentUser(session);
        if (!userSessionService.isBanned(user)) {
            redirectAttributes.addFlashAttribute("error", "仅封禁账号可访问申诉页面");
            return "redirect:/profile";
        }
        BanAppeal latest = banAppealService.findLatestByUser(user.getId());
        model.addAttribute("latestAppeal", latest);
        model.addAttribute("canSubmit", latest == null || latest.getStatus() != BanAppeal.STATUS_PENDING);
        return "site/appeal";
    }

    @PostMapping
    public String submitAppeal(@RequestParam String content,
                               @RequestParam(required = false) String imageUrls,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        User user = userSessionService.getCurrentUser(session);
        try {
            banAppealService.submitAppeal(user, content, imageUrls);
            redirectAttributes.addFlashAttribute("success", "申诉已提交，请等待管理员审核");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/appeal";
    }
}
