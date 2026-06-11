package org.example.webfinalwork.service;

import org.example.webfinalwork.entity.Board;
import org.example.webfinalwork.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 工作台待办统计（供 ModelAdvice 使用，避免在 Advice 中散落多 Service 调用）
 */
@Service
public class DashboardService {

    @Autowired
    private BanAppealService banAppealService;

    @Autowired
    private BoardBanService boardBanService;

    @Autowired
    private BoardService boardService;

    @Autowired
    private PostService postService;

    public int pendingAccountAppeals(User user) {
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return 0;
        }
        return banAppealService.countPending();
    }

    public int pendingBoardAudit(User user) {
        if (user == null || !"BOARD_OWNER".equals(user.getRole())) {
            return 0;
        }
        Board board = boardService.findByOwnerId(user.getId());
        return board == null ? 0 : postService.countPendingAuditByBoard(board.getId());
    }

    public int pendingBoardBanAppeals(User user) {
        if (user == null || !"BOARD_OWNER".equals(user.getRole())) {
            return 0;
        }
        Board board = boardService.findByOwnerId(user.getId());
        return board == null ? 0 : boardBanService.countPendingAppeals(board.getId());
    }

    public List<Long> bannedBoardIds(User user) {
        if (user == null) {
            return Collections.emptyList();
        }
        return boardBanService.findBannedBoardIds(user.getId());
    }
}
