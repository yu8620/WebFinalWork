package org.example.webfinalwork.service;

import org.example.webfinalwork.entity.Board;
import org.example.webfinalwork.entity.BoardBanAppeal;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.BoardBanAppealMapper;
import org.example.webfinalwork.mapper.BoardBanMapper;
import org.example.webfinalwork.mapper.BoardMapper;
import org.example.webfinalwork.mapper.UserMapper;
import org.example.webfinalwork.support.AppealFormSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BoardBanAppealService {

    @Autowired
    private BoardBanAppealMapper boardBanAppealMapper;

    @Autowired
    private BoardBanMapper boardBanMapper;

    @Autowired
    private BoardMapper boardMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private OperationLogService operationLogService;

    public BoardBanAppeal findLatest(Long boardId, Long userId) {
        return boardBanAppealMapper.findLatestByBoardAndUser(boardId, userId);
    }

    @Transactional
    public BoardBanAppeal submitAppeal(User user, Long boardId, String content, String imageUrlsRaw) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("请先登录");
        }
        Board board = boardMapper.findById(boardId);
        if (board == null) {
            throw new IllegalArgumentException("板块不存在");
        }
        if (boardBanMapper.countByBoardAndUser(boardId, user.getId()) == 0) {
            throw new IllegalArgumentException("仅在本板块被封禁时可提交申诉");
        }
        if (boardBanAppealMapper.countPendingByBoardAndUser(boardId, user.getId()) > 0) {
            throw new IllegalArgumentException("您在本板块已有待审核的申诉，请等待板块主处理");
        }

        String contentTrim = AppealFormSupport.requireContent(content);
        BoardBanAppeal appeal = new BoardBanAppeal();
        appeal.setBoardId(boardId);
        appeal.setUserId(user.getId());
        appeal.setContent(contentTrim);
        appeal.setImageList(AppealFormSupport.parseImageUrls(imageUrlsRaw));
        appeal.setStatus(BoardBanAppeal.STATUS_PENDING);
        boardBanAppealMapper.insert(appeal);

        notificationService.notifyBoardOwnerBanAppealPending(board, user, appeal.getId(), contentTrim);
        return appeal;
    }

    @Transactional
    public void approve(Long appealId, User reviewer, String note, String clientIp) {
        BoardBanAppeal appeal = requirePending(appealId);
        Board board = requireOwnedBoard(reviewer, appeal.getBoardId());
        User target = userMapper.findById(appeal.getUserId());
        if (target == null) {
            throw new IllegalArgumentException("申诉用户不存在");
        }

        String reviewerNote = AppealFormSupport.trimNote(note);
        int updated = boardBanAppealMapper.review(appealId, BoardBanAppeal.STATUS_APPROVED,
                reviewer.getId(), reviewerNote);
        if (updated == 0) {
            throw new IllegalArgumentException("申诉已处理或不存在");
        }

        boardBanMapper.delete(board.getId(), target.getId());
        notificationService.notifyBoardBanAppealApproved(target, board, reviewer, reviewerNote);
        notificationService.notifyBoardUnbanned(target, board, reviewer);
        notificationService.markBoardBanAppealPendingHandled(appealId);

        operationLogService.log(reviewer.getId(), reviewer.getUsername(), "UPDATE", "board_ban_appeals",
                appealId, "板块主通过封禁申诉并解封用户：" + target.getUsername(), clientIp);
    }

    @Transactional
    public void reject(Long appealId, User reviewer, String note, String clientIp) {
        BoardBanAppeal appeal = requirePending(appealId);
        requireOwnedBoard(reviewer, appeal.getBoardId());
        User target = userMapper.findById(appeal.getUserId());
        if (target == null) {
            throw new IllegalArgumentException("申诉用户不存在");
        }
        String reviewerNote = AppealFormSupport.requireRejectNote(note);

        int updated = boardBanAppealMapper.review(appealId, BoardBanAppeal.STATUS_REJECTED,
                reviewer.getId(), reviewerNote);
        if (updated == 0) {
            throw new IllegalArgumentException("申诉已处理或不存在");
        }

        Board board = boardMapper.findById(appeal.getBoardId());
        notificationService.notifyBoardBanAppealRejected(target, board, reviewer, reviewerNote);
        notificationService.markBoardBanAppealPendingHandled(appealId);

        operationLogService.log(reviewer.getId(), reviewer.getUsername(), "UPDATE", "board_ban_appeals",
                appealId, "板块主驳回封禁申诉：" + target.getUsername(), clientIp);
    }

    private BoardBanAppeal requirePending(Long appealId) {
        BoardBanAppeal appeal = boardBanAppealMapper.findById(appealId);
        if (appeal == null) {
            throw new IllegalArgumentException("申诉不存在");
        }
        if (appeal.getStatus() == null || appeal.getStatus() != BoardBanAppeal.STATUS_PENDING) {
            throw new IllegalArgumentException("该申诉已处理");
        }
        return appeal;
    }

    private Board requireOwnedBoard(User reviewer, Long boardId) {
        Board board = boardMapper.findById(boardId);
        if (board == null || board.getOwnerId() == null || reviewer == null
                || !board.getOwnerId().equals(reviewer.getId())) {
            throw new IllegalArgumentException("无权审核该板块的申诉");
        }
        return board;
    }
}
