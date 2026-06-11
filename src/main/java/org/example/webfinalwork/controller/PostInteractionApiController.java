package org.example.webfinalwork.controller;

import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.common.Result;
import org.example.webfinalwork.config.RequireLogin;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.service.PostInteractionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/posts")
@RequireLogin
public class PostInteractionApiController {

    @Autowired
    private PostInteractionService postInteractionService;

    @PostMapping("/{postId}/like")
    public Result<Map<String, Object>> toggleLike(@PathVariable Long postId, HttpSession session) {
        User user = (User) session.getAttribute("user");
        try {
            return Result.ok(postInteractionService.toggleLike(user, postId));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    @PostMapping("/{postId}/favorite")
    public Result<Map<String, Object>> toggleFavorite(@PathVariable Long postId, HttpSession session) {
        User user = (User) session.getAttribute("user");
        try {
            return Result.ok(postInteractionService.toggleFavorite(user, postId));
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }
}
