package org.example.webfinalwork.service;

import org.example.webfinalwork.entity.Board;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.BoardMapper;
import org.example.webfinalwork.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BoardService {

    @Autowired
    private BoardMapper boardMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationService notificationService;

    public List<Board> findAll() {
        return boardMapper.findAll();
    }

    public Board findById(Long id) {
        return boardMapper.findById(id);
    }

    public Board findByOwnerId(Long ownerId) {
        return boardMapper.findByOwnerId(ownerId);
    }

    public void createBoardWithOwner(Board board, String ownerUsername, User operator) {
        if (board.getName() == null || board.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("板块名称不能为空");
        }
        if (ownerUsername == null || ownerUsername.trim().isEmpty()) {
            throw new IllegalArgumentException("新建板块必须任命板块主");
        }
        boardMapper.insert(board);
        appointBoardOwner(board.getId(), ownerUsername.trim(), false, operator);
    }

    public void updateBoardWithOwner(Board board, String ownerUsername, User operator) {
        if (board.getName() == null || board.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("板块名称不能为空");
        }
        Board exist = boardMapper.findById(board.getId());
        if (exist == null) {
            throw new IllegalArgumentException("板块不存在");
        }
        if (ownerUsername == null || ownerUsername.trim().isEmpty()) {
            throw new IllegalArgumentException("板块必须指定板块主");
        }
        board.setOwnerId(exist.getOwnerId());
        boardMapper.update(board);
        appointBoardOwner(board.getId(), ownerUsername.trim(), true, operator);
    }

    public void appointBoardOwner(Long boardId, String ownerUsername, boolean allowSameOwner, User operator) {
        User newOwner = userMapper.findByUsername(ownerUsername);
        if (newOwner == null) {
            throw new IllegalArgumentException("板块主用户不存在：" + ownerUsername);
        }
        if ("ADMIN".equals(newOwner.getRole())) {
            throw new IllegalArgumentException("管理员账号不能兼任板块主");
        }
        Board board = boardMapper.findById(boardId);
        if (board == null) {
            throw new IllegalArgumentException("板块不存在");
        }
        Board ownedBoard = boardMapper.findByOwnerId(newOwner.getId());
        if (ownedBoard != null && !ownedBoard.getId().equals(boardId)) {
            throw new IllegalArgumentException("用户已是「" + ownedBoard.getName() + "」板块主，一人只能管理一个板块");
        }
        if (board.getOwnerId() != null && board.getOwnerId().equals(newOwner.getId())) {
            if (!"BOARD_OWNER".equals(newOwner.getRole())) {
                userMapper.updateRole(newOwner.getId(), "BOARD_OWNER");
            }
            return;
        }
        Long previousOwnerId = board.getOwnerId();
        User previousOwner = previousOwnerId != null ? userMapper.findById(previousOwnerId) : null;
        if (!allowSameOwner || board.getOwnerId() == null || !board.getOwnerId().equals(newOwner.getId())) {
            if (previousOwner != null && !previousOwner.getId().equals(newOwner.getId())
                    && "BOARD_OWNER".equals(previousOwner.getRole())) {
                userMapper.updateRole(previousOwner.getId(), "USER");
            }
            board.setOwnerId(newOwner.getId());
            boardMapper.update(board);
            if (!"BOARD_OWNER".equals(newOwner.getRole())) {
                userMapper.updateRole(newOwner.getId(), "BOARD_OWNER");
            }
        }
        Board updatedBoard = boardMapper.findById(boardId);
        notificationService.notifyBoardOwnerAppointed(newOwner, updatedBoard, operator);
        if (previousOwner != null && !previousOwner.getId().equals(newOwner.getId())) {
            notificationService.notifyBoardOwnerRemoved(previousOwner, updatedBoard, operator, newOwner.getUsername());
        }
    }

    public boolean isBoardOwnerOf(User user, Long boardId) {
        if (user == null || boardId == null || !"BOARD_OWNER".equals(user.getRole())) {
            return false;
        }
        Board board = boardMapper.findById(boardId);
        return board != null && user.getId().equals(board.getOwnerId());
    }

    public boolean canModerateBoard(User user, Long boardId) {
        return isBoardOwnerOf(user, boardId);
    }

    public boolean canAuditPost(User user, Post post) {
        return post != null && isBoardOwnerOf(user, post.getBoardId());
    }

    public String getModerationRoleLabel(User user, Long boardId) {
        return isBoardOwnerOf(user, boardId) ? "板块主" : null;
    }

    public void deleteBoard(Long id, int postCount) {
        if (postCount > 0) {
            throw new IllegalArgumentException("该板块下还有帖子，无法删除");
        }
        Board exist = boardMapper.findById(id);
        if (exist == null) {
            throw new IllegalArgumentException("板块不存在");
        }
        if (exist.getOwnerId() != null) {
            User owner = userMapper.findById(exist.getOwnerId());
            if (owner != null && "BOARD_OWNER".equals(owner.getRole())) {
                userMapper.updateRole(owner.getId(), "USER");
            }
        }
        boardMapper.delete(id);
    }
}
