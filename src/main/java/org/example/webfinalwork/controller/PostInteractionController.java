package org.example.webfinalwork.controller;



import jakarta.servlet.http.HttpSession;

import org.example.webfinalwork.config.RequireLogin;

import org.example.webfinalwork.entity.User;

import org.example.webfinalwork.service.PostInteractionService;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;



@Controller

@RequestMapping("/posts")

public class PostInteractionController {



    @Autowired

    private PostInteractionService postInteractionService;



    /** 兼容旧表单提交（页面已改为 AJAX，保留作后备） */

    @PostMapping("/{postId}/like")

    @RequireLogin

    public String toggleLike(@PathVariable Long postId, HttpSession session,
                             RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("user");

        try {
            postInteractionService.toggleLike(user, postId);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/posts/" + postId;

    }



    @PostMapping("/{postId}/favorite")

    @RequireLogin

    public String toggleFavorite(@PathVariable Long postId, HttpSession session,
                                 RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("user");

        try {
            postInteractionService.toggleFavorite(user, postId);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/posts/" + postId;

    }

}

