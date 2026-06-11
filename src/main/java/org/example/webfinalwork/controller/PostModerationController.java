package org.example.webfinalwork.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.config.RequireLogin;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.PostMapper;
import org.example.webfinalwork.service.BoardService;
import org.example.webfinalwork.service.PostService;
import org.example.webfinalwork.service.UserService;
import org.example.webfinalwork.util.IpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/posts")
public class PostModerationController {

    @Autowired
    private PostService postService;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private BoardService boardService;

    @Autowired
    private UserService userService;

    @PostMapping("/{postId}/moderate/top")
    @RequireLogin
    public String toggleTop(@PathVariable Long postId,
                            HttpSession session,
                            HttpServletRequest request,
                            RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        Post post = postMapper.findById(postId);
        if (!canModerate(user, post, redirectAttributes)) {
            return redirectTarget(postId, post);
        }
        int newTop = post.getIsTop() != null && post.getIsTop() == 1 ? 0 : 1;
        postService.setTop(postId, newTop);
        logModeration(user, post, request, newTop == 1 ? "置顶" : "取消置顶");
        redirectAttributes.addFlashAttribute("success", newTop == 1 ? "帖子已置顶" : "已取消置顶");
        return "redirect:/posts/" + postId;
    }

    @PostMapping("/{postId}/moderate/essence")
    @RequireLogin
    public String toggleEssence(@PathVariable Long postId,
                                HttpSession session,
                                HttpServletRequest request,
                                RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        Post post = postMapper.findById(postId);
        if (!canModerate(user, post, redirectAttributes)) {
            return redirectTarget(postId, post);
        }
        int newEssence = post.getIsEssence() != null && post.getIsEssence() == 1 ? 0 : 1;
        postService.setEssence(postId, newEssence);
        logModeration(user, post, request, newEssence == 1 ? "加精" : "取消加精");
        redirectAttributes.addFlashAttribute("success", newEssence == 1 ? "帖子已加精" : "已取消加精");
        return "redirect:/posts/" + postId;
    }

    @PostMapping("/{postId}/moderate/delete")
    @RequireLogin
    public String deletePost(@PathVariable Long postId,
                             HttpSession session,
                             HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        Post post = postMapper.findById(postId);
        if (!canModerate(user, post, redirectAttributes)) {
            return redirectTarget(postId, post);
        }
        Long boardId = post.getBoardId();
        String title = post.getTitle();
        if (!postService.deletePost(postId)) {
            redirectAttributes.addFlashAttribute("error", "删除失败，请稍后重试");
            return "redirect:/posts/" + postId;
        }
        String role = boardService.getModerationRoleLabel(user, post.getBoardId());
        userService.logOperation(user.getId(), user.getUsername(), "DELETE", "posts",
                post.getId(), role + "删除帖子：" + title, IpUtil.getClientIp(request));
        redirectAttributes.addFlashAttribute("success", "帖子已删除");
        return "redirect:/boards/" + boardId;
    }

    private boolean canModerate(User user, Post post, RedirectAttributes redirectAttributes) {
        if (post == null) {
            redirectAttributes.addFlashAttribute("error", "帖子不存在");
            return false;
        }
        if (!postService.isApproved(post)) {
            redirectAttributes.addFlashAttribute("error", "仅可对已通过审核的帖子执行管理操作");
            return false;
        }
        if (!boardService.canModerateBoard(user, post.getBoardId())) {
            redirectAttributes.addFlashAttribute("error", "您没有权限管理此帖子");
            return false;
        }
        return true;
    }

    private String redirectTarget(Long postId, Post post) {
        return post == null ? "redirect:/" : "redirect:/posts/" + postId;
    }

    private void logModeration(User user, Post post, HttpServletRequest request, String action) {
        if (user == null || post == null) {
            return;
        }
        String role = boardService.getModerationRoleLabel(user, post.getBoardId());
        userService.logOperation(user.getId(), user.getUsername(), "UPDATE", "posts",
                post.getId(), role + action + "：" + post.getTitle(), IpUtil.getClientIp(request));
    }
}
