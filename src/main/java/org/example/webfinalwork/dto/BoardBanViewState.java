package org.example.webfinalwork.dto;

import lombok.Data;

/** 板块封禁在前台的展示状态（Service 产出，Controller 写入 Model） */
@Data
public class BoardBanViewState {
    private boolean active;
    private String message;
    private Long boardId;

    public static BoardBanViewState inactive() {
        BoardBanViewState state = new BoardBanViewState();
        state.active = false;
        return state;
    }

    public static BoardBanViewState active(Long boardId, String message) {
        BoardBanViewState state = new BoardBanViewState();
        state.active = true;
        state.boardId = boardId;
        state.message = message;
        return state;
    }
}
