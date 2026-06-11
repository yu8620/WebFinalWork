package org.example.webfinalwork.service.notification;

import org.example.webfinalwork.entity.Notification;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.NotificationMapper;
import org.example.webfinalwork.mapper.UserMapper;
import org.example.webfinalwork.service.UserSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountNotificationSender {

    @Autowired
    private NotificationWriter writer;

    @Autowired
    private NotificationMapper notificationMapper;

    @Autowired
    private UserMapper userMapper;

    public void notifyAccountBanned(User user, User operator) {
        if (user == null || user.getId() == null) {
            return;
        }
        writer.insertSystem(user.getId(), operator, "ACCOUNT_BANNED",
                "您的账号已被封禁", UserSessionService.BAN_BANNER_MESSAGE);
    }

    public void notifyAccountUnbanned(User user, User operator) {
        if (user == null || user.getId() == null) {
            return;
        }
        writer.insertSystem(user.getId(), operator, "ACCOUNT_UNBANNED",
                "您的账号已解除封禁",
                "管理员已解除对您账号的封禁，您现在可以正常发帖、回复、点赞和收藏。");
    }

    public void ensureBanNotification(User user) {
        if (user == null || user.getId() == null || user.getStatus() == null || user.getStatus() == 1) {
            return;
        }
        List<Notification> list = notificationMapper.findByUserIdAndType(user.getId(), "ACCOUNT_BANNED");
        if (list.isEmpty()) {
            notifyAccountBanned(user, null);
        }
    }

    public void notifyAdminsNewAppeal(User appealer, Long appealId, String contentPreview) {
        if (appealer == null || appealId == null) {
            return;
        }
        List<Long> adminIds = userMapper.findAdminIds();
        String preview = NotificationWriter.truncate(contentPreview, 80);
        for (Long adminId : adminIds) {
            Notification n = new Notification();
            n.setUserId(adminId);
            n.setSenderId(appealer.getId());
            n.setSenderName(appealer.getUsername());
            n.setType("APPEAL_PENDING");
            n.setTitle("有新的封禁申诉待审核");
            n.setContent(appealer.getUsername() + " 提交了封禁申诉：" + preview);
            n.setPostId(appealId);
            writer.insertRaw(n);
        }
    }

    public void notifyAppealApproved(User user, User admin, String adminNote) {
        if (user == null || user.getId() == null) {
            return;
        }
        String content = "您的封禁申诉已通过，账号已解除封禁。";
        if (adminNote != null && !adminNote.isBlank()) {
            content += " 管理员备注：" + adminNote;
        }
        writer.insertSystem(user.getId(), admin, "APPEAL_APPROVED", "封禁申诉已通过", content);
    }

    public void notifyAppealRejected(User user, User admin, String adminNote) {
        if (user == null || user.getId() == null) {
            return;
        }
        String content = "您的封禁申诉未通过。";
        if (adminNote != null && !adminNote.isBlank()) {
            content += " 理由：" + adminNote;
        }
        content += " 您可修改说明后重新提交申诉。";
        writer.insertSystem(user.getId(), admin, "APPEAL_REJECTED", "封禁申诉已驳回", content);
    }
}
