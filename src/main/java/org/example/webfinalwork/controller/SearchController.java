package org.example.webfinalwork.controller;

import org.example.webfinalwork.common.PageResult;
import org.example.webfinalwork.common.SearchScope;
import org.example.webfinalwork.common.SearchSort;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.service.BoardService;
import org.example.webfinalwork.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class SearchController {

    @Autowired
    private SearchService searchService;

    @Autowired
    private BoardService boardService;

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String q,
                         @RequestParam(required = false, defaultValue = SearchScope.ALL) String scope,
                         @RequestParam(required = false, defaultValue = SearchSort.TIME_DESC) String sort,
                         @RequestParam(required = false) Long boardId,
                         @RequestParam(defaultValue = "1") int page,
                         Model model) {
        String keyword = searchService.normalizeKeyword(q);
        String safeScope = SearchScope.normalize(scope);
        String safeSort = SearchSort.normalize(sort);
        model.addAttribute("keyword", keyword);
        model.addAttribute("scope", safeScope);
        model.addAttribute("sort", safeSort);
        model.addAttribute("boardId", boardId);
        model.addAttribute("boards", boardService.findAll());

        if (!keyword.isEmpty()) {
            PageResult<Post> postPage = searchService.searchPosts(keyword, safeScope, safeSort, boardId, page);
            List<User> matchedUsers = searchService.searchUsers(keyword);
            model.addAttribute("postPage", postPage);
            model.addAttribute("matchedUsers", matchedUsers);
            if (postPage.getTotal() == 0) {
                model.addAttribute("fallbackHotPosts", searchService.findGlobalHotPosts(5));
            }
        }

        return "site/search";
    }
}
