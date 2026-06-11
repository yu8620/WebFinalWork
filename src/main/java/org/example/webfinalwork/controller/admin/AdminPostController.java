package org.example.webfinalwork.controller.admin;

import org.example.webfinalwork.config.RequireAdmin;
import org.example.webfinalwork.service.BoardService;
import org.example.webfinalwork.service.PostService;
import org.example.webfinalwork.support.AdminPageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/posts")
@RequireAdmin
public class AdminPostController {

    @Autowired
    private PostService postService;

    @Autowired
    private BoardService boardService;

    @Autowired
    private AdminPageHelper adminPageHelper;

    @GetMapping
    public String postList(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(required = false) String keyword,
                           @RequestParam(required = false) Long boardId,
                           @RequestParam(required = false) Integer auditStatus,
                           Model model) {
        adminPageHelper.addSidebarModel(model);
        model.addAttribute("activePage", "posts");
        model.addAttribute("postPage", postService.findAdminPaged(page, keyword, boardId, auditStatus));
        model.addAttribute("boards", boardService.findAll());
        adminPageHelper.addFilterModel(model, keyword, null, null, boardId, auditStatus, null, null);
        return "admin/posts";
    }
}
