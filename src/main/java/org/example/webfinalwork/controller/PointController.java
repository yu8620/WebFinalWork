package org.example.webfinalwork.controller;

import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.common.PageResult;
import org.example.webfinalwork.config.RequireLogin;
import org.example.webfinalwork.entity.*;
import org.example.webfinalwork.common.ShopItemTypes;
import org.example.webfinalwork.service.PointService;
import org.example.webfinalwork.service.RewardWarehouseService;
import org.example.webfinalwork.service.UserSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/points")
@RequireLogin
public class PointController {

    @Autowired
    private PointService pointService;

    @Autowired
    private UserSessionService userSessionService;

    @Autowired
    private RewardWarehouseService rewardWarehouseService;

    @GetMapping
    public String hub(@RequestParam(defaultValue = "feed") String tab,
                      HttpSession session, Model model) {
        User user = userSessionService.refreshAndValidate(session);
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        model.addAttribute("dash", pointService.buildSignInDashboard(user.getId()));
        model.addAttribute("signedToday", pointService.hasSignedToday(user.getId()));
        model.addAttribute("activeTab", "rank".equals(tab) ? "rank" : "feed");
        model.addAttribute("signFeed", pointService.recentSignFeed(20));
        model.addAttribute("signRank", pointService.signInRank(20));
        model.addAttribute("rules", pointService.listRules());
        model.addAttribute("recentRecords", pointService.listRecords(user.getId(), 1).getItems());
        return "site/points";
    }

    @PostMapping("/sign-in")
    public String signIn(HttpSession session, RedirectAttributes redirectAttributes) {
        User user = userSessionService.getCurrentUser(session);
        userSessionService.requireWritable(user);
        try {
            SignIn signIn = pointService.signIn(user.getId());
            int signXp = pointService.lastSignInXp(user.getId());
            redirectAttributes.addFlashAttribute("success",
                    "签到成功！获得 " + signIn.getPointsAwarded() + " 积分、"
                            + signXp + " 经验，已连续签到 " + signIn.getStreakDays() + " 天");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/points";
    }

    @GetMapping("/history")
    public String history(@RequestParam(defaultValue = "1") int page,
                          HttpSession session, Model model) {
        User user = userSessionService.getCurrentUser(session);
        PageResult<PointRecord> pageResult = pointService.listRecords(user.getId(), page);
        model.addAttribute("pageResult", pageResult);
        model.addAttribute("balance", pointService.getBalance(user.getId()));
        return "site/points-history";
    }

    @GetMapping("/rank")
    public String rank(HttpSession session, Model model) {
        User user = userSessionService.getCurrentUser(session);
        List<User> topUsers = pointService.leaderboard(20);
        model.addAttribute("topUsers", topUsers);
        model.addAttribute("myRank", pointService.userRank(user.getId()));
        model.addAttribute("balance", pointService.getBalance(user.getId()));
        return "site/points-rank";
    }

    @GetMapping("/shop")
    public String shop(@RequestParam(defaultValue = "1") int page,
                       HttpSession session, Model model) {
        User user = userSessionService.getCurrentUser(session);
        model.addAttribute("items", pointService.listShopItems());
        model.addAttribute("ownedItemIds", pointService.ownedShopItemIds(user.getId()));
        model.addAttribute("balance", pointService.getBalance(user.getId()));
        model.addAttribute("orderPage", pointService.listOrders(user.getId(), page));
        return "site/points-shop";
    }

    @GetMapping("/warehouse")
    public String warehouse(HttpSession session, Model model) {
        User user = userSessionService.getCurrentUser(session);
        model.addAttribute("rewards", rewardWarehouseService.listRewards(user.getId()));
        model.addAttribute("currentFrame", rewardWarehouseService.currentFrame(user.getId()));
        model.addAttribute("currentBadge", rewardWarehouseService.currentBadge(user.getId()));
        model.addAttribute("shopItemTypes", ShopItemTypes.class);
        return "site/points-warehouse";
    }

    @PostMapping("/warehouse/{id}/equip-frame")
    public String equipFrame(@PathVariable Long id,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User user = userSessionService.getCurrentUser(session);
        try {
            rewardWarehouseService.equipAvatarFrame(user.getId(), id);
            userSessionService.refreshAndValidate(session);
            redirectAttributes.addFlashAttribute("success", "头像框已装备，全站可见");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/points/warehouse";
    }

    @PostMapping("/warehouse/{id}/equip-badge")
    public String equipBadge(@PathVariable Long id,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User user = userSessionService.getCurrentUser(session);
        try {
            rewardWarehouseService.equipBadge(user.getId(), id);
            userSessionService.refreshAndValidate(session);
            redirectAttributes.addFlashAttribute("success", "纪念徽章已展示，其他用户可见");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/points/warehouse";
    }

    @PostMapping("/warehouse/unequip-frame")
    public String unequipFrame(HttpSession session, RedirectAttributes redirectAttributes) {
        User user = userSessionService.getCurrentUser(session);
        rewardWarehouseService.unequipAvatarFrame(user.getId());
        userSessionService.refreshAndValidate(session);
        redirectAttributes.addFlashAttribute("success", "已卸下头像框");
        return "redirect:/points/warehouse";
    }

    @PostMapping("/warehouse/unequip-badge")
    public String unequipBadge(HttpSession session, RedirectAttributes redirectAttributes) {
        User user = userSessionService.getCurrentUser(session);
        rewardWarehouseService.unequipBadge(user.getId());
        userSessionService.refreshAndValidate(session);
        redirectAttributes.addFlashAttribute("success", "已隐藏纪念徽章");
        return "redirect:/points/warehouse";
    }

    @PostMapping("/shop/{id}/redeem")
    public String redeem(@PathVariable Long id,
                         @RequestParam(defaultValue = "1") int quantity,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        User user = userSessionService.getCurrentUser(session);
        userSessionService.requireWritable(user);
        try {
            ShopOrder order = pointService.redeem(user.getId(), id, quantity);
            redirectAttributes.addFlashAttribute("success",
                    "兑换成功！「" + order.getItemName() + "」已存入奖励仓库，消耗 "
                            + order.getTotalPoints() + " 积分");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/points/warehouse";
    }
}
