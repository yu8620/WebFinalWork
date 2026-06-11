package org.example.webfinalwork.service.notification;

import org.example.webfinalwork.entity.Notification;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.NotificationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
class NotificationWriter {

    @Autowired
    private NotificationMapper notificationMapper;

    void insertSystem(Long userId, User operator, String type, String title, String content) {
        Notification n = new Notification();
        n.setUserId(userId);
        if (operator != null) {
            n.setSenderId(operator.getId());
            n.setSenderName(operator.getUsername());
        } else {
            n.setSenderName("系统");
        }
        n.setType(type);
        n.setTitle(title);
        n.setContent(content);
        notificationMapper.insert(n);
    }

    void insertBoard(Long userId, User operator, Long boardId, String type, String title, String content) {
        Notification n = new Notification();
        n.setUserId(userId);
        if (operator != null) {
            n.setSenderId(operator.getId());
            n.setSenderName(operator.getUsername());
        } else {
            n.setSenderName("系统");
        }
        n.setType(type);
        n.setTitle(title);
        n.setContent(content);
        n.setReplyId(boardId);
        notificationMapper.insert(n);
    }

    void insertInteraction(Long userId, User sender, String type,
                           String title, String content, Long postId, Long replyId) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setSenderId(sender.getId());
        n.setSenderName(sender.getUsername());
        n.setType(type);
        n.setTitle(title);
        n.setContent(content);
        n.setPostId(postId);
        n.setReplyId(replyId);
        notificationMapper.insert(n);
    }

    void insertRaw(Notification notification) {
        notificationMapper.insert(notification);
    }

    static String truncate(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max) + "...";
    }
}
