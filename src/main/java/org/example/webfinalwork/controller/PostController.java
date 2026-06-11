package org.example.webfinalwork.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.config.RequireLogin;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.service.BoardBanService;
import org.example.webfinalwork.service.BoardService;
import org.example.webfinalwork.service.NotificationService;
import org.example.webfinalwork.service.PostService;
import org.example.webfinalwork.service.ReplyService;
import org.example.webfinalwork.service.UserService;
import org.example.webfinalwork.service.UserSessionService;
import org.example.webfinalwork.support.PostDetailViewHelper;
import org.example.webfinalwork.util.IpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private ReplyService replyService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserSessionService userSessionService;

    @Autowired
    private BoardService boardService;

    @Autowired
    private BoardBanService boardBanService;

    @Autowired
    private PostDetailViewHelper postDetailViewHelper;

    @GetMapping("/{postId}")
    public String postDetail(@PathVariable Long postId,
                             @RequestParam(required = false) String from,
                             Model model,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Post post = postService.findByIdWithoutView(postId);
        User user = (User) session.getAttribute("user");
        if (post == null || !postService.canViewPost(post, user)) {
            redirectAttributes.addFlashAttribute("error", "帖子不存在或未通过审核");
            return "redirect:/";
        }
        post = postService.findById(postId);
        postDetailViewHelper.populate(model, post, user, postId, "audit".equals(from));
        postDetailViewHelper.applyBoardBanState(model, boardBanService.resolveViewState(user, post.getBoardId()));
        return "site/post-detail";
    }

    @PostMapping("/{postId}/replies")
    @RequireLogin
    public String addReply(@PathVariable Long postId,
                           @RequestParam String content,
                           HttpSession session,
                           HttpServletRequest request,
                           RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        Long parentId = null;
        String parentIdStr = request.getParameter("parentId");
        if (parentIdStr != null && !parentIdStr.isEmpty()) {
            parentId = Long.valueOf(parentIdStr);
        }
        try {
            replyService.addReply(user, postId, content, parentId, IpUtil.getClientIp(request));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/posts/" + postId;
    }

    @PostMapping("/{postId}/delete")
    @RequireLogin
    public String deletePost(@PathVariable Long postId,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        Post post = postService.findById(postId);
        if (post == null) {
            redirectAttributes.addFlashAttribute("error", "帖子不存在");
            return "redirect:/";
        }

        boolean isAuthor = post.getUserId().equals(user.getId());
        boolean canModerate = boardService.canModerateBoard(user, post.getBoardId());
        if (canModerate && !postService.isApproved(post)) {
            redirectAttributes.addFlashAttribute("error", "待审核帖子请使用「通过」或「驳回」，不可直接删除");
            return "redirect:/posts/" + postId + "?from=audit";
        }
        if (!isAuthor && !canModerate) {
            redirectAttributes.addFlashAttribute("error", "您没有权限删除此帖子");
            return "redirect:/posts/" + postId;
        }

        boolean refunded = postService.hasHelpTag(post)
                && !Integer.valueOf(1).equals(post.getBountyClaimed())
                && post.getRewardPoints() != null && post.getRewardPoints() > 0;
        if (!postService.deletePost(postId)) {
            redirectAttributes.addFlashAttribute("error", "删除失败，请稍后重试");
            return "redirect:/posts/" + postId;
        }
        if (isAuthor && refunded) {
            userSessionService.updateSessionUser(session, userService.findById(user.getId()));
            redirectAttributes.addFlashAttribute("success", "帖子已删除，未发放的悬赏积分已退还");
        }
        return "redirect:/boards/" + post.getBoardId();
    }

    @GetMapping("/{postId}/edit")
    @RequireLogin
    public String editPostPage(@PathVariable Long postId,
                               @RequestParam(required = false, defaultValue = "false") boolean resubmit,
                               HttpSession session,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        Post post = postService.findByIdWithoutView(postId);
        if (post == null) {
            redirectAttributes.addFlashAttribute("error", "帖子不存在");
            return "redirect:/";
        }
        if (resubmit) {
            if (!post.getUserId().equals(user.getId()) || !postService.isRejected(post)) {
                redirectAttributes.addFlashAttribute("error", "仅可修改被驳回且未发布的帖子");
                return "redirect:/notifications";
            }
            model.addAttribute("resubmitMode", true);
        } else if (!post.getUserId().equals(user.getId())) {
            redirectAttributes.addFlashAttribute("error", "仅作者本人可编辑帖子");
            return "redirect:/posts/" + postId;
        } else if (postService.isRejected(post)) {
            redirectAttributes.addFlashAttribute("error", "驳回帖请通过通知中心的「修改并重新提交」入口编辑");
            return "redirect:/notifications";
        }
        model.addAttribute("post", post);
        model.addAttribute("board", post.getBoardName());
        model.addAttribute("selectedTags", post.getTags() != null ? post.getTags().split(",") : new String[0]);
        return "site/post-edit";
    }

    @PostMapping("/{postId}/edit")
    @RequireLogin
    public String updatePost(@PathVariable Long postId,
                             @RequestParam String title,
                             @RequestParam String content,
                             @RequestParam(value = "tags", required = false) String[] tags,
                             @RequestParam(required = false) Integer rewardPoints,
                             @RequestParam(required = false) String resubmit,
                             HttpSession session,
                             HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        Post post = postService.findByIdWithoutView(postId);
        if (post == null) {
            redirectAttributes.addFlashAttribute("error", "帖子不存在");
            return "redirect:/";
        }
        boolean resubmitMode = "1".equals(resubmit);
        if (resubmitMode) {
            if (!post.getUserId().equals(user.getId()) || !postService.isRejected(post)) {
                redirectAttributes.addFlashAttribute("error", "仅可重新提交被驳回的帖子");
                return "redirect:/notifications";
            }
        } else if (!post.getUserId().equals(user.getId())) {
            redirectAttributes.addFlashAttribute("error", "仅作者本人可编辑帖子");
            return "redirect:/posts/" + postId;
        } else if (postService.isRejected(post)) {
            redirectAttributes.addFlashAttribute("error", "驳回帖请通过通知中心的「修改并重新提交」入口保存");
            return "redirect:/notifications";
        }

        post.setTitle(title.trim());
        post.setContent(content);
        post.setRewardPoints(rewardPoints != null ? rewardPoints : 0);
        post.setTags(tags != null && tags.length > 0 ? String.join(",", tags) : "");

        try {
            if (resubmitMode) {
                if (postService.updateAndResubmit(post, user)) {
                    userSessionService.updateSessionUser(session, userService.findById(user.getId()));
                    Post saved = postService.findByIdWithoutView(postId);
                    notificationService.notifyBoardOwnerPendingPost(saved, user);
                    postService.logOperation(user.getId(), user.getUsername(), "UPDATE", "posts",
                            postId, "用户修改并重新提交审核：" + post.getTitle(), IpUtil.getClientIp(request));
                    redirectAttributes.addFlashAttribute("success", "帖子已重新提交，请等待板块主审核");
                    return "redirect:/notifications";
                }
                redirectAttributes.addFlashAttribute("error", "重新提交失败，请稍后重试");
                return "redirect:/posts/" + postId + "/edit?resubmit=true";
            }

            if (postService.updatePost(post, user)) {
                userSessionService.updateSessionUser(session, userService.findById(user.getId()));
                postService.logOperation(user.getId(), user.getUsername(), "UPDATE", "posts",
                        postId, "用户编辑了帖子：" + post.getTitle(), IpUtil.getClientIp(request));
                return "redirect:/posts/" + postId;
            }
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return resubmitMode
                    ? "redirect:/posts/" + postId + "/edit?resubmit=true"
                    : "redirect:/posts/" + postId + "/edit";
        }
        redirectAttributes.addFlashAttribute("error", "保存失败，请稍后重试");
        return "redirect:/posts/" + postId + "/edit";
    }
}
