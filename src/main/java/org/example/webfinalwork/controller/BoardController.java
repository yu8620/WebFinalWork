package org.example.webfinalwork.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.config.RequireLogin;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.service.BoardBanService;
import org.example.webfinalwork.support.BoardBanViewHelper;
import org.example.webfinalwork.service.BoardService;
import org.example.webfinalwork.service.NotificationService;
import org.example.webfinalwork.service.PostService;
import org.example.webfinalwork.service.SearchService;
import org.example.webfinalwork.service.UserService;
import org.example.webfinalwork.service.UserSessionService;
import org.example.webfinalwork.util.IpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/boards")
public class BoardController {
    
    @Autowired
    private BoardService boardService;

    @Autowired
    private PostService postService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserSessionService userSessionService;

    @Autowired
    private BoardBanService boardBanService;

    @Autowired
    private SearchService searchService;
    
    @GetMapping("/{boardId}")
    public String boardDetail(@PathVariable Long boardId,
                              @RequestParam(defaultValue = "1") int page,
                              @RequestParam(required = false) String tag,
                              Model model,
                              HttpSession session) {
        model.addAttribute("board", boardService.findById(boardId));
        model.addAttribute("postPage", postService.findByBoardIdPaged(boardId, tag, page));
        model.addAttribute("currentTag", postService.normalizeTag(tag));
        model.addAttribute("currentBoardId", boardId);
        model.addAttribute("boardHotPosts", searchService.findBoardHotPosts(boardId, 5));
        User user = (User) session.getAttribute("user");
        BoardBanViewHelper.apply(model, boardBanService.resolveViewState(user, boardId));
        return "site/board";
    }
    
    @GetMapping("/{boardId}/posts/new")
    @RequireLogin
    public String newPostPage(@PathVariable Long boardId, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("boardId", boardId);
        model.addAttribute("board", boardService.findById(boardId));
        BoardBanViewHelper.apply(model, boardBanService.resolveViewState(user, boardId));
        return "site/post-new";
    }
    
    @PostMapping("/{boardId}/posts")
    @RequireLogin
    public String createPost(@PathVariable Long boardId,
                             Post post,
                             @RequestParam(value = "tags", required = false) String[] tags,
                             HttpSession session,
                             HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        post.setBoardId(boardId);
        post.setUserId(user.getId());

        if (tags != null && tags.length > 0) {
            post.setTags(String.join(",", tags));
        }

        boolean autoApprove = "ADMIN".equals(user.getRole())
                || boardService.isBoardOwnerOf(user, boardId);
        try {
            if (!postService.createPost(post, autoApprove, user)) {
                redirectAttributes.addFlashAttribute("error", "发布失败，请稍后重试");
                return "redirect:/boards/" + boardId + "/posts/new";
            }
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/boards/" + boardId + "/posts/new";
        }
        userSessionService.updateSessionUser(session, userService.findById(user.getId()));
        postService.logOperation(user.getId(), user.getUsername(), "INSERT", "posts",
                post.getId(), "用户发布了新帖子：" + post.getTitle(), IpUtil.getClientIp(request));
        if (autoApprove) {
            return "redirect:/posts/" + post.getId();
        }
        notificationService.notifyBoardOwnerPendingPost(post, user);
        redirectAttributes.addFlashAttribute("success", "帖子已提交，等待板块主审核通过后将公开展示");
        return "redirect:/boards/" + boardId;
    }
}
