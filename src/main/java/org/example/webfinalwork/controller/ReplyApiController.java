package org.example.webfinalwork.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.common.Result;
import org.example.webfinalwork.config.RequireLogin;
import org.example.webfinalwork.entity.Reply;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.mapper.PostMapper;
import org.example.webfinalwork.service.PostService;
import org.example.webfinalwork.service.ReplyService;
import org.example.webfinalwork.util.IpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class ReplyApiController {

    @Autowired
    private ReplyService replyService;

    @Autowired
    private PostService postService;

    @Autowired
    private PostMapper postMapper;

    @PostMapping("/{postId}/replies")
    @RequireLogin
    public Result<Reply> addReply(@PathVariable Long postId,
                                  @RequestBody Map<String, Object> body,
                                  HttpSession session,
                                  HttpServletRequest request) {
        User user = (User) session.getAttribute("user");

        String content = body.get("content") != null ? body.get("content").toString().trim() : "";
        if (content.isEmpty()) {
            return Result.fail("回复内容不能为空");
        }

        Long parentId = null;
        if (body.get("parentId") != null && !body.get("parentId").toString().isEmpty()) {
            parentId = Long.valueOf(body.get("parentId").toString());
        }

        try {
            Reply reply = replyService.addReply(user, postId, content, parentId, IpUtil.getClientIp(request));
            return Result.ok("回复成功", reply);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/{postId}/replies")
    public Result<List<Reply>> listReplies(@PathVariable Long postId, HttpSession session) {
        Post post = postMapper.findById(postId);
        User user = (User) session.getAttribute("user");
        if (post == null || !postService.canViewPost(post, user)) {
            return Result.fail("无权查看该帖子回复");
        }
        if (!postService.isApproved(post)) {
            return Result.ok(List.of());
        }
        return Result.ok(replyService.findReplyTree(postId, user));
    }

    @PostMapping("/{postId}/replies/{replyId}/like")
    @RequireLogin
    public Result<Map<String, Object>> toggleReplyLike(@PathVariable Long postId,
                                                       @PathVariable Long replyId,
                                                       HttpSession session) {
        User user = (User) session.getAttribute("user");
        try {
            return Result.ok(replyService.toggleReplyLike(user, postId, replyId));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @PutMapping("/{postId}/replies/{replyId}")
    @RequireLogin
    public Result<Reply> updateReply(@PathVariable Long postId,
                                     @PathVariable Long replyId,
                                     @RequestBody Map<String, Object> body,
                                     HttpSession session,
                                     HttpServletRequest request) {
        User user = (User) session.getAttribute("user");
        String content = body.get("content") != null ? body.get("content").toString().trim() : "";
        if (content.isEmpty()) {
            return Result.fail("回复内容不能为空");
        }
        try {
            Reply reply = replyService.updateReply(user, postId, replyId, content, IpUtil.getClientIp(request));
            return Result.ok("修改成功", reply);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/{postId}/replies/{replyId}/adopt")
    @RequireLogin
    public Result<Reply> adoptReply(@PathVariable Long postId,
                                    @PathVariable Long replyId,
                                    HttpSession session,
                                    HttpServletRequest request) {
        User user = (User) session.getAttribute("user");
        try {
            Reply reply = replyService.adoptReply(user, postId, replyId, IpUtil.getClientIp(request));
            return Result.ok("已采纳该回复并发放悬赏积分", reply);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @DeleteMapping("/{postId}/replies/{replyId}")
    @RequireLogin
    public Result<Void> deleteReply(@PathVariable Long postId,
                                    @PathVariable Long replyId,
                                    HttpSession session,
                                    HttpServletRequest request) {
        User user = (User) session.getAttribute("user");
        try {
            replyService.deleteReply(user, postId, replyId, IpUtil.getClientIp(request));
            return Result.ok("删除成功", null);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }
}
