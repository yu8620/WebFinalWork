package org.example.webfinalwork.controller;

import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.common.Result;
import org.example.webfinalwork.config.RequireLogin;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserApiController {

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/mention")
    @RequireLogin
    public Result<List<String>> mentionSuggestions(@RequestParam(required = false) String keyword,
                                                 HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (keyword == null || keyword.trim().length() < 1) {
            return Result.ok(Collections.emptyList());
        }
        List<String> names = userMapper.searchUsernames(keyword.trim());
        names.removeIf(name -> name.equals(user.getUsername()));
        return Result.ok(names);
    }
}
