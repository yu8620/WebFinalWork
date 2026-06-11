package org.example.webfinalwork.controller;

import org.example.webfinalwork.entity.Board;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.service.BoardService;
import org.example.webfinalwork.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {
    
    @Autowired
    private BoardService boardService;

    @Autowired
    private SearchService searchService;
    
    @GetMapping("/")
    public String index(Model model) {
        List<Board> boards = boardService.findAll();
        model.addAttribute("boards", boards);

        // 首页推荐：互动量（回复、点赞、收藏）最高的已通过帖子
        List<Post> hotPosts = searchService.findHomeRecommendedPosts();
        model.addAttribute("hotPosts", hotPosts);

        return "site/index";
    }
}