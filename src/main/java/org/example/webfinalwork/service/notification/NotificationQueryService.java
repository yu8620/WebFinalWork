package org.example.webfinalwork.service.notification;

import org.example.webfinalwork.entity.Notification;
import org.example.webfinalwork.mapper.NotificationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationQueryService {

    @Autowired
    private NotificationMapper notificationMapper;

    public List<Notification> findByUserId(Long userId) {
        return notificationMapper.findByUserId(userId);
    }

    public int countUnread(Long userId) {
        return notificationMapper.countUnread(userId);
    }

    public void markAsRead(Long id, Long userId) {
        notificationMapper.markAsRead(id, userId);
    }

    public void markAllAsRead(Long userId) {
        notificationMapper.markAllAsRead(userId);
    }

    public void deleteByPostId(Long postId) {
        notificationMapper.deleteByPostId(postId);
    }

    public List<Notification> findAuditPendingAlerts(Long userId) {
        return notificationMapper.findByUserIdAndType(userId, "AUDIT_PENDING");
    }

    public List<Notification> findAppealPendingAlerts(Long userId) {
        return notificationMapper.findByUserIdAndType(userId, "APPEAL_PENDING");
    }

    public void markAuditPendingHandled(Long postId) {
        notificationMapper.markAllAuditPendingReadByPost(postId);
    }

    public void markAppealPendingHandled(Long appealId) {
        notificationMapper.markAllAppealPendingReadByAppealId(appealId);
    }

    public List<Notification> findBoardBanAppealPendingAlerts(Long userId) {
        return notificationMapper.findByUserIdAndType(userId, "BOARD_BAN_APPEAL_PENDING");
    }

    public void markBoardBanAppealPendingHandled(Long appealId) {
        notificationMapper.markAllBoardBanAppealPendingReadByAppealId(appealId);
    }
}
