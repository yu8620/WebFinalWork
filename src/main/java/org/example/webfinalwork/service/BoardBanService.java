package org.example.webfinalwork.service;

import org.example.webfinalwork.common.PageResult;
import org.example.webfinalwork.entity.Board;
import org.example.webfinalwork.entity.BoardBan;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.dto.BoardBanViewState;
import org.example.webfinalwork.entity.BoardBanAppeal;
import org.example.webfinalwork.mapper.BoardBanAppealMapper;
import org.example.webfinalwork.mapper.BoardBanMapper;
import org.example.webfinalwork.mapper.BoardMapper;
import org.example.webfinalwork.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BoardBanService {

    public static final String BOARD_BAN_MESSAGE = "你已被本板块封禁，无法在本板块进行此操作";
    private static final int APPEAL_PAGE_SIZE = 10;

    @Autowired
    private BoardBanMapper boardBanMapper;

    @Autowired
    private BoardBanAppealMapper boardBanAppealMapper;

    @Autowired
    private BoardMapper boardMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserSessionService userSessionService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private OperationLogService operationLogService;

    public boolean isBanned(Long boardId, Long userId) {
        if (boardId == null || userId == null) {
            return false;
        }
        return boardBanMapper.countByBoardAndUser(boardId, userId) > 0;
    }

    public List<Long> findBannedBoardIds(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return boardBanMapper.findBoardIdsByUserId(userId);
    }

    public List<BoardBan> findByBoardId(Long boardId) {
        return boardBanMapper.findByBoardId(boardId);
    }

    public int countPendingAppeals(Long boardId) {
        return boardBanAppealMapper.countPendingByBoard(boardId);
    }

    public PageResult<BoardBanAppeal> findAppealsPaged(Long boardId, int page, Integer status) {
        int safePage = Math.max(page, 1);
        int offset = (safePage - 1) * APPEAL_PAGE_SIZE;
        int total = boardBanAppealMapper.countByBoard(boardId, status);
        var items = boardBanAppealMapper.findByBoardPaged(boardId, status, offset, APPEAL_PAGE_SIZE);
        return PageResult.of(items, safePage, APPEAL_PAGE_SIZE, total);
    }

    public void requireBoardWritable(User user, Long boardId) {
        userSessionService.requireWritable(user);
        if (isBanned(boardId, user.getId())) {
            throw new IllegalArgumentException(BOARD_BAN_MESSAGE);
        }
    }

    public void requirePostWritable(User user, Post post) {
        if (post == null) {
            throw new IllegalArgumentException("帖子不存在");
        }
        requireBoardWritable(user, post.getBoardId());
    }

    @Transactional
    public void banUser(Board board, User operator, String targetUsername, String reason, String clientIp) {
        validateOperator(board, operator);
        if (targetUsername == null || targetUsername.isBlank()) {
            throw new IllegalArgumentException("请填写要封禁的用户名");
        }
        User target = userMapper.findByUsername(targetUsername.trim());
        if (target == null) {
            throw new IllegalArgumentException("用户不存在：" + targetUsername);
        }
        validateBanTarget(board, operator, target);
        if (isBanned(board.getId(), target.getId())) {
            throw new IllegalArgumentException("该用户已在本板块被封禁");
        }

        BoardBan ban = new BoardBan();
        ban.setBoardId(board.getId());
        ban.setUserId(target.getId());
        ban.setBannedBy(operator.getId());
        ban.setReason(trim(reason));
        boardBanMapper.insert(ban);

        notificationService.notifyBoardBanned(target, board, operator, ban.getReason());
        operationLogService.log(operator.getId(), operator.getUsername(), "INSERT", "board_bans",
                ban.getId(), "板块主封禁用户「" + target.getUsername() + "」于「" + board.getName() + "」", clientIp);
    }

    @Transactional
    public void unbanUser(Board board, User operator, Long targetUserId, String clientIp) {
        validateOperator(board, operator);
        if (targetUserId == null) {
            throw new IllegalArgumentException("用户无效");
        }
        User target = userMapper.findById(targetUserId);
        if (target == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (!isBanned(board.getId(), targetUserId)) {
            throw new IllegalArgumentException("该用户未在本板块被封禁");
        }
        boardBanMapper.delete(board.getId(), targetUserId);
        notificationService.notifyBoardUnbanned(target, board, operator);
        operationLogService.log(operator.getId(), operator.getUsername(), "DELETE", "board_bans",
                targetUserId, "板块主解封用户「" + target.getUsername() + "」于「" + board.getName() + "」", clientIp);
    }

    private void validateOperator(Board board, User operator) {
        if (board == null || operator == null) {
            throw new IllegalArgumentException("无权操作");
        }
        if (board.getOwnerId() == null || !board.getOwnerId().equals(operator.getId())) {
            throw new IllegalArgumentException("仅本板块主可管理板块封禁");
        }
    }

    private void validateBanTarget(Board board, User operator, User target) {
        if (target.getId().equals(operator.getId())) {
            throw new IllegalArgumentException("不能封禁自己");
        }
        if ("ADMIN".equals(target.getRole())) {
            throw new IllegalArgumentException("不能封禁管理员账号");
        }
        if (board.getOwnerId() != null && board.getOwnerId().equals(target.getId())) {
            throw new IllegalArgumentException("不能封禁本板块主");
        }
    }

    public String buildBannerMessage(Board board) {
        if (board == null) {
            return "你已被本板块封禁，仅可浏览本板块内容，无法发帖、回复、点赞或收藏。";
        }
        return "你已被「" + board.getName() + "」板块封禁，仅可浏览本板块内容，无法发帖、回复、点赞或收藏。";
    }

    public Board findBoard(Long boardId) {
        return boardMapper.findById(boardId);
    }

    public BoardBanViewState resolveViewState(User user, Long boardId) {
        if (user == null || boardId == null || !isBanned(boardId, user.getId())) {
            return BoardBanViewState.inactive();
        }
        return BoardBanViewState.active(boardId, buildBannerMessage(boardMapper.findById(boardId)));
    }

    private String trim(String s) {
        return s != null ? s.trim() : null;
    }
}
