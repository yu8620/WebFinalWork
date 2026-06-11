package org.example.webfinalwork.controller;

import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.common.Result;
import org.example.webfinalwork.config.RequireLogin;
import org.example.webfinalwork.entity.Notification;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.entity.Board;
import org.example.webfinalwork.service.BoardService;
import org.example.webfinalwork.service.NotificationService;
import org.example.webfinalwork.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private PostService postService;

    @Autowired
    private BoardService boardService;

    /**
     * 消息通知中心
     */
    @GetMapping
    @RequireLogin
    public String notificationCenter(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        List<Notification> all = notificationService.findByUserId(user.getId());
        List<Notification> notifications = all.stream()
                .filter(n -> !"AUDIT_PENDING".equals(n.getType())
                        && !"APPEAL_PENDING".equals(n.getType())
                        && !"BOARD_BAN_APPEAL_PENDING".equals(n.getType()))
                .toList();
        model.addAttribute("notifications", notifications);
        model.addAttribute("unreadCount", notificationService.countUnread(user.getId()));
        if ("ADMIN".equals(user.getRole())) {
            model.addAttribute("adminAppealAlerts", notificationService.findAppealPendingAlerts(user.getId()));
        }
        if ("BOARD_OWNER".equals(user.getRole())) {
            Board board = boardService.findByOwnerId(user.getId());
            if (board != null) {
                model.addAttribute("boardOwnerAuditAlerts", notificationService.findAuditPendingAlerts(user.getId()));
                model.addAttribute("boardOwnerBanAppealAlerts", notificationService.findBoardBanAppealPendingAlerts(user.getId()));
                model.addAttribute("ownedBoardName", board.getName());
                model.addAttribute("pendingAuditCount", postService.countPendingAuditByBoard(board.getId()));
            }
        }
        return "site/notifications";
    }

    @PostMapping("/{id}/read")
    @RequireLogin
    public String markRead(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        notificationService.markAsRead(id, user.getId());
        return "redirect:/notifications";
    }

    @PostMapping("/read-all")
    @RequireLogin
    public String markAllRead(HttpSession session) {
        User user = (User) session.getAttribute("user");
        notificationService.markAllAsRead(user.getId());
        return "redirect:/notifications";
    }

    /**
     * 未读数量 API（导航栏角标）
     */
    @GetMapping("/api/unread-count")
    @ResponseBody
    public Result<Map<String, Integer>> unreadCount(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.ok(Map.of("count", 0));
        }
        return Result.ok(Map.of("count", notificationService.countUnread(user.getId())));
    }
}
