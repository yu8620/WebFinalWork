package org.example.webfinalwork.service;

import org.example.webfinalwork.entity.Board;
import org.example.webfinalwork.entity.Notification;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.Reply;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.service.notification.AccountNotificationSender;
import org.example.webfinalwork.service.notification.BoardNotificationSender;
import org.example.webfinalwork.service.notification.InteractionNotificationSender;
import org.example.webfinalwork.service.notification.NotificationQueryService;
import org.example.webfinalwork.support.NotificationType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/** 通知模块门面：查询、账号/板块/互动类通知分派到子服务 */
@Service
public class NotificationService {

    public static final int MAX_REPLY_IMAGES = NotificationContentService.MAX_REPLY_IMAGES;

    @Autowired
    private NotificationQueryService queryService;

    @Autowired
    private AccountNotificationSender accountSender;

    @Autowired
    private BoardNotificationSender boardSender;

    @Autowired
    private InteractionNotificationSender interactionSender;

    @Autowired
    private NotificationContentService notificationContentService;

    public List<Notification> findByUserId(Long userId) {
        return queryService.findByUserId(userId);
    }

    public int countUnread(Long userId) {
        return queryService.countUnread(userId);
    }

    public void markAsRead(Long id, Long userId) {
        queryService.markAsRead(id, userId);
    }

    public void markAllAsRead(Long userId) {
        queryService.markAllAsRead(userId);
    }

    public void deleteByPostId(Long postId) {
        queryService.deleteByPostId(postId);
    }

    public void notifyBoardOwnerPendingPost(Post post, User author) {
        boardSender.notifyBoardOwnerPendingPost(post, author);
    }

    public void notifyReplyAdopted(Post post, Reply reply, User op, int points) {
        interactionSender.notifyReplyAdopted(post, reply, op, points);
    }

    public void notifyPostRejected(Post post, User operator) {
        boardSender.notifyPostRejected(post, operator);
    }

    public void notifyBoardOwnerAppointed(User newOwner, Board board, User operator) {
        boardSender.notifyBoardOwnerAppointed(newOwner, board, operator);
    }

    public void notifyBoardOwnerRemoved(User previousOwner, Board board, User operator, String newOwnerUsername) {
        boardSender.notifyBoardOwnerRemoved(previousOwner, board, operator, newOwnerUsername);
    }

    public void notifyAccountBanned(User user, User operator) {
        accountSender.notifyAccountBanned(user, operator);
    }

    public void notifyAccountUnbanned(User user, User operator) {
        accountSender.notifyAccountUnbanned(user, operator);
    }

    public void ensureBanNotification(User user) {
        accountSender.ensureBanNotification(user);
    }

    public List<Notification> findAuditPendingAlerts(Long userId) {
        return queryService.findAuditPendingAlerts(userId);
    }

    public List<Notification> findAppealPendingAlerts(Long userId) {
        return queryService.findAppealPendingAlerts(userId);
    }

    public void markAuditPendingHandled(Long postId) {
        queryService.markAuditPendingHandled(postId);
    }

    public void markAppealPendingHandled(Long appealId) {
        queryService.markAppealPendingHandled(appealId);
    }

    public void notifyAdminsNewAppeal(User appealer, Long appealId, String contentPreview) {
        accountSender.notifyAdminsNewAppeal(appealer, appealId, contentPreview);
    }

    public void notifyAppealApproved(User user, User admin, String adminNote) {
        accountSender.notifyAppealApproved(user, admin, adminNote);
    }

    public void notifyBoardBanned(User user, Board board, User operator, String reason) {
        boardSender.notifyBoardBanned(user, board, operator, reason);
    }

    public void notifyBoardUnbanned(User user, Board board, User operator) {
        boardSender.notifyBoardUnbanned(user, board, operator);
    }

    public void notifyBoardOwnerBanAppealPending(Board board, User appealer, Long appealId, String contentPreview) {
        boardSender.notifyBoardOwnerBanAppealPending(board, appealer, appealId, contentPreview);
    }

    public void notifyBoardBanAppealApproved(User user, Board board, User reviewer, String note) {
        boardSender.notifyBoardBanAppealApproved(user, board, reviewer, note);
    }

    public void notifyBoardBanAppealRejected(User user, Board board, User reviewer, String note) {
        boardSender.notifyBoardBanAppealRejected(user, board, reviewer, note);
    }

    public List<Notification> findBoardBanAppealPendingAlerts(Long userId) {
        return queryService.findBoardBanAppealPendingAlerts(userId);
    }

    public void markBoardBanAppealPendingHandled(Long appealId) {
        queryService.markBoardBanAppealPendingHandled(appealId);
    }

    public void notifyAppealRejected(User user, User admin, String adminNote) {
        accountSender.notifyAppealRejected(user, admin, adminNote);
    }

    public void notifyAfterReply(User sender, Post post, Reply reply, Reply parentReply, String content) {
        interactionSender.notifyAfterReply(sender, post, reply, parentReply, content);
    }

    public String formatMentions(String content) {
        return notificationContentService.formatMentions(content);
    }

    public String formatReplyContent(String content) {
        return notificationContentService.formatReplyContent(content);
    }

    public boolean containsImage(String content) {
        return notificationContentService.containsImage(content);
    }

    public int countReplyImages(String content) {
        return notificationContentService.countReplyImages(content);
    }

    public void validateReplyImages(String content) {
        notificationContentService.validateReplyImages(content);
    }

    /** @deprecated 使用 {@link NotificationType#label(String)} */
    public static String typeLabel(String type) {
        return NotificationType.label(type);
    }

    /** @deprecated 使用 {@link NotificationType#cssClass(String)} */
    public static String typeCssClass(String type) {
        return NotificationType.cssClass(type);
    }
}
