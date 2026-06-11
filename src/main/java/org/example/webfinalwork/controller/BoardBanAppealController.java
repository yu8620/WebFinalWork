package org.example.webfinalwork.controller;

import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.config.RequireLogin;
import org.example.webfinalwork.entity.Board;
import org.example.webfinalwork.entity.BoardBanAppeal;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.service.BoardBanAppealService;
import org.example.webfinalwork.service.BoardBanService;
import org.example.webfinalwork.support.BoardBanViewHelper;
import org.example.webfinalwork.service.UserSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/board-ban-appeal")
@RequireLogin
public class BoardBanAppealController {

    @Autowired
    private BoardBanAppealService boardBanAppealService;

    @Autowired
    private BoardBanService boardBanService;

    @Autowired
    private UserSessionService userSessionService;

    @GetMapping("/{boardId}")
    public String appealPage(@PathVariable Long boardId,
                             HttpSession session,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        User user = userSessionService.getCurrentUser(session);
        Board board = boardBanService.findBoard(boardId);
        if (board == null) {
            redirectAttributes.addFlashAttribute("error", "板块不存在");
            return "redirect:/";
        }
        if (!boardBanService.isBanned(boardId, user.getId())) {
            redirectAttributes.addFlashAttribute("error", "仅在本板块被封禁时可提交申诉");
            return "redirect:/boards/" + boardId;
        }
        BoardBanAppeal latest = boardBanAppealService.findLatest(boardId, user.getId());
        model.addAttribute("board", board);
        model.addAttribute("latestAppeal", latest);
        model.addAttribute("canSubmit", latest == null || latest.getStatus() != BoardBanAppeal.STATUS_PENDING);
        BoardBanViewHelper.apply(model, boardBanService.resolveViewState(user, boardId));
        return "site/board-ban-appeal";
    }

    @PostMapping("/{boardId}")
    public String submitAppeal(@PathVariable Long boardId,
                               @RequestParam String content,
                               @RequestParam(required = false) String imageUrls,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        User user = userSessionService.getCurrentUser(session);
        try {
            boardBanAppealService.submitAppeal(user, boardId, content, imageUrls);
            redirectAttributes.addFlashAttribute("success", "申诉已提交，请等待板块主审核");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/board-ban-appeal/" + boardId;
    }
}
