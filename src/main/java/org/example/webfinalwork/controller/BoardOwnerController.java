package org.example.webfinalwork.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.common.Result;
import org.example.webfinalwork.config.RequireBoardOwner;
import org.example.webfinalwork.entity.Board;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.PostMapper;
import org.example.webfinalwork.service.BoardBanAppealService;
import org.example.webfinalwork.service.BoardBanService;
import org.example.webfinalwork.service.BoardService;
import org.example.webfinalwork.service.NotificationService;
import org.example.webfinalwork.service.PostService;
import org.example.webfinalwork.service.UserService;
import org.example.webfinalwork.util.IpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/board-owner")
@RequireBoardOwner
public class BoardOwnerController {

    @Autowired
    private BoardService boardService;

    @Autowired
    private PostService postService;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    @Autowired
    private BoardBanService boardBanService;

    @Autowired
    private BoardBanAppealService boardBanAppealService;

    private Board requireOwnedBoard(User user) {
        Board board = boardService.findByOwnerId(user.getId());
        if (board == null) {
            throw new IllegalStateException("当前账号未绑定板块，请联系管理员任命");
        }
        return board;
    }

    private boolean canAudit(User user, Post post) {
        return post != null && boardService.canAuditPost(user, post);
    }

    @GetMapping
    public String home() {
        return "redirect:/board-owner/audit";
    }

    @GetMapping("/audit")
    public String auditQueue(@RequestParam(defaultValue = "1") int page,
                             Model model,
                             HttpSession session) {
        User user = (User) session.getAttribute("user");
        Board board = requireOwnedBoard(user);
        model.addAttribute("board", board);
        model.addAttribute("pendingCount", postService.countPendingAuditByBoard(board.getId()));
        model.addAttribute("auditPage", postService.findPendingAuditByBoardPaged(board.getId(), page));
        return "board-owner/audit";
    }

    @GetMapping("/api/pending-audit-count")
    @ResponseBody
    public Result<Map<String, Integer>> pendingAuditCount(HttpSession session) {
        User user = (User) session.getAttribute("user");
        Board board = boardService.findByOwnerId(user.getId());
        int count = board == null ? 0 : postService.countPendingAuditByBoard(board.getId());
        return Result.ok(Map.of("count", count));
    }

    @PostMapping("/posts/{id}/approve")
    public String approvePost(@PathVariable Long id,
                              @RequestParam(required = false, defaultValue = "audit") String redirect,
                              HttpSession session,
                              HttpServletRequest request,
                              RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        Post post = postMapper.findById(id);
        if (!canAudit(user, post)) {
            redirectAttributes.addFlashAttribute("error", "无权审核该帖子");
            return "redirect:/board-owner/audit";
        }
        postService.approvePost(id);
        notificationService.markAuditPendingHandled(id);
        userService.logOperation(user.getId(), user.getUsername(), "UPDATE", "posts",
                id, "板块主审核通过帖子：" + post.getTitle(), IpUtil.getClientIp(request));
        redirectAttributes.addFlashAttribute("success", "已通过帖子：" + post.getTitle());
        return "audit".equals(redirect) ? "redirect:/board-owner/audit" : "redirect:/posts/" + id;
    }

    @PostMapping("/posts/{id}/reject")
    public String rejectPost(@PathVariable Long id,
                             @RequestParam(required = false, defaultValue = "audit") String redirect,
                             HttpSession session,
                             HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        Post post = postMapper.findById(id);
        if (!canAudit(user, post)) {
            redirectAttributes.addFlashAttribute("error", "无权审核该帖子");
            return "redirect:/board-owner/audit";
        }
        postService.rejectPost(id);
        notificationService.notifyPostRejected(post, user);
        notificationService.markAuditPendingHandled(id);
        userService.logOperation(user.getId(), user.getUsername(), "UPDATE", "posts",
                id, "板块主驳回帖子：" + post.getTitle(), IpUtil.getClientIp(request));
        redirectAttributes.addFlashAttribute("success", "已驳回帖子：" + post.getTitle());
        return "audit".equals(redirect) ? "redirect:/board-owner/audit" : "redirect:/posts/" + id;
    }

    @GetMapping("/bans")
    public String banManagement(@RequestParam(defaultValue = "1") int page,
                                @RequestParam(required = false) Integer appealStatus,
                                Model model,
                                HttpSession session) {
        User user = (User) session.getAttribute("user");
        Board board = requireOwnedBoard(user);
        model.addAttribute("board", board);
        model.addAttribute("banList", boardBanService.findByBoardId(board.getId()));
        model.addAttribute("pendingAppealCount", boardBanService.countPendingAppeals(board.getId()));
        model.addAttribute("appealPage", boardBanService.findAppealsPaged(board.getId(), page, appealStatus));
        model.addAttribute("appealStatus", appealStatus);
        return "board-owner/bans";
    }

    @PostMapping("/bans")
    public String banUser(@RequestParam String username,
                          @RequestParam(required = false) String reason,
                          HttpSession session,
                          HttpServletRequest request,
                          RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        Board board = requireOwnedBoard(user);
        try {
            boardBanService.banUser(board, user, username, reason, IpUtil.getClientIp(request));
            redirectAttributes.addFlashAttribute("success", "已封禁用户：" + username.trim());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/board-owner/bans";
    }

    @PostMapping("/bans/{userId}/unban")
    public String unbanUser(@PathVariable Long userId,
                            HttpSession session,
                            HttpServletRequest request,
                            RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        Board board = requireOwnedBoard(user);
        try {
            boardBanService.unbanUser(board, user, userId, IpUtil.getClientIp(request));
            redirectAttributes.addFlashAttribute("success", "已解除板块封禁");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/board-owner/bans";
    }

    @PostMapping("/ban-appeals/{id}/approve")
    public String approveBanAppeal(@PathVariable Long id,
                                   @RequestParam(required = false) String reviewerNote,
                                   HttpSession session,
                                   HttpServletRequest request,
                                   RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        try {
            boardBanAppealService.approve(id, user, reviewerNote, IpUtil.getClientIp(request));
            redirectAttributes.addFlashAttribute("success", "已通过申诉并解封用户");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/board-owner/bans";
    }

    @PostMapping("/ban-appeals/{id}/reject")
    public String rejectBanAppeal(@PathVariable Long id,
                                  @RequestParam String reviewerNote,
                                  HttpSession session,
                                  HttpServletRequest request,
                                  RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        try {
            boardBanAppealService.reject(id, user, reviewerNote, IpUtil.getClientIp(request));
            redirectAttributes.addFlashAttribute("success", "已驳回申诉");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/board-owner/bans";
    }
}
