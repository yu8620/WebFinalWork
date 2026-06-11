package org.example.webfinalwork.support;

import org.example.webfinalwork.dto.BoardBanViewState;
import org.springframework.ui.Model;

/** 将板块封禁视图状态写入 Thymeleaf Model */
public final class BoardBanViewHelper {

    private BoardBanViewHelper() {
    }

    public static void apply(Model model, BoardBanViewState state) {
        if (state == null) {
            model.addAttribute("boardBanActive", false);
            return;
        }
        model.addAttribute("boardBanActive", state.isActive());
        if (state.isActive()) {
            model.addAttribute("boardBanMessage", state.getMessage());
            model.addAttribute("boardBanBoardId", state.getBoardId());
        }
    }
}
