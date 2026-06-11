package org.example.webfinalwork.service.notification;

import org.example.webfinalwork.entity.Board;
import org.example.webfinalwork.entity.Notification;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.BoardMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BoardNotificationSender {

    @Autowired
    private NotificationWriter writer;

    @Autowired
    private BoardMapper boardMapper;

    public void notifyBoardOwnerPendingPost(Post post, User author) {
        if (post == null || post.getBoardId() == null) {
            return;
        }
        Board board = boardMapper.findById(post.getBoardId());
        if (board == null || board.getOwnerId() == null) {
            return;
        }
        if (board.getOwnerId().equals(author.getId())) {
            return;
        }
        writer.insertInteraction(board.getOwnerId(), author, "AUDIT_PENDING",
                "有新帖子待审核",
                author.getUsername() + " 在「" + board.getName() + "」发布了帖子「" + post.getTitle() + "」，请及时审核。",
                post.getId(), null);
    }

    public void notifyPostRejected(Post post, User operator) {
        if (post == null || post.getUserId() == null) {
            return;
        }
        writer.insertInteraction(post.getUserId(), operator, "AUDIT_REJECT",
                "您的帖子未通过审核",
                "帖子「" + post.getTitle() + "」已被板块主驳回，请修改后重新发布。",
                post.getId(), null);
    }

    public void notifyBoardOwnerAppointed(User newOwner, Board board, User operator) {
        if (newOwner == null || newOwner.getId() == null || board == null) {
            return;
        }
        writer.insertSystem(newOwner.getId(), operator, "BOARD_OWNER_APPOINTED",
                "您已被任命为板块版主",
                "您已成为「" + board.getName() + "」板块版主，可进入板块主工作台审核帖子、置顶、加精与管理板块封禁。");
    }

    public void notifyBoardOwnerRemoved(User previousOwner, Board board, User operator, String newOwnerUsername) {
        if (previousOwner == null || previousOwner.getId() == null || board == null) {
            return;
        }
        String successor = (newOwnerUsername != null && !newOwnerUsername.isBlank())
                ? newOwnerUsername : "其他用户";
        writer.insertSystem(previousOwner.getId(), operator, "BOARD_OWNER_REMOVED",
                "您已不再担任板块版主",
                "管理员已调整「" + board.getName() + "」板块版主，您已不再担任该职务。新任版主：" + successor + "。");
    }

    public void notifyBoardBanned(User user, Board board, User operator, String reason) {
        if (user == null || board == null) {
            return;
        }
        String content = "板块主已将您在「" + board.getName() + "」板块的互动权限封禁，您仍可浏览本板块，但无法发帖、回复、点赞或收藏。";
        if (reason != null && !reason.isBlank()) {
            content += " 原因：" + reason;
        }
        content += " 如有异议可提交板块申诉。";
        writer.insertBoard(user.getId(), operator, board.getId(), "BOARD_BANNED",
                "你已被「" + board.getName() + "」板块封禁", content);
    }

    public void notifyBoardUnbanned(User user, Board board, User operator) {
        if (user == null || board == null) {
            return;
        }
        writer.insertBoard(user.getId(), operator, board.getId(), "BOARD_UNBANNED",
                "「" + board.getName() + "」板块封禁已解除",
                "您在「" + board.getName() + "」板块的互动权限已恢复，可以正常发帖、回复、点赞和收藏。");
    }

    public void notifyBoardOwnerBanAppealPending(Board board, User appealer, Long appealId, String contentPreview) {
        if (board == null || board.getOwnerId() == null || appealer == null || appealId == null) {
            return;
        }
        Notification n = new Notification();
        n.setUserId(board.getOwnerId());
        n.setSenderId(appealer.getId());
        n.setSenderName(appealer.getUsername());
        n.setType("BOARD_BAN_APPEAL_PENDING");
        n.setTitle("有新的板块封禁申诉待审核");
        n.setContent(appealer.getUsername() + " 在「" + board.getName() + "」提交封禁申诉："
                + NotificationWriter.truncate(contentPreview, 80));
        n.setPostId(appealId);
        n.setReplyId(board.getId());
        writer.insertRaw(n);
    }

    public void notifyBoardBanAppealApproved(User user, Board board, User reviewer, String note) {
        if (user == null || board == null) {
            return;
        }
        String content = "您在「" + board.getName() + "」的封禁申诉已通过，本板块互动权限已恢复。";
        if (note != null && !note.isBlank()) {
            content += " 板块主备注：" + note;
        }
        writer.insertBoard(user.getId(), reviewer, board.getId(), "BOARD_BAN_APPEAL_APPROVED",
                "板块封禁申诉已通过", content);
    }

    public void notifyBoardBanAppealRejected(User user, Board board, User reviewer, String note) {
        if (user == null || board == null) {
            return;
        }
        String content = "您在「" + board.getName() + "」的封禁申诉未通过。";
        if (note != null && !note.isBlank()) {
            content += " 理由：" + note;
        }
        content += " 您可修改说明后重新提交申诉。";
        writer.insertBoard(user.getId(), reviewer, board.getId(), "BOARD_BAN_APPEAL_REJECTED",
                "板块封禁申诉已驳回", content);
    }
}
