package org.example.webfinalwork.service.notification;

import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.Reply;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class InteractionNotificationSender {

    private static final Pattern MENTION_PATTERN = Pattern.compile("@([\\w\\u4e00-\\u9fa5]{2,20})");

    @Autowired
    private NotificationWriter writer;

    @Autowired
    private UserMapper userMapper;

    public void notifyReplyAdopted(Post post, Reply reply, User op, int points) {
        if (reply.getUserId() == null) {
            return;
        }
        writer.insertInteraction(reply.getUserId(), op, "REWARD",
                "您的回复被楼主采纳",
                "您在求助帖「" + post.getTitle() + "」中的回复获得 " + points + " 积分奖励。",
                post.getId(), reply.getId());
    }

    public void notifyAfterReply(User sender, Post post, Reply reply, Reply parentReply, String content) {
        Set<Long> notified = new HashSet<>();
        String preview = NotificationWriter.truncate(content, 100);

        if (post.getUserId() != null && !post.getUserId().equals(sender.getId())) {
            writer.insertInteraction(post.getUserId(), sender, "REPLY",
                    sender.getUsername() + " 回复了你的帖子", preview, post.getId(), reply.getId());
            notified.add(post.getUserId());
        }

        if (parentReply != null && parentReply.getUserId() != null
                && !parentReply.getUserId().equals(sender.getId())
                && !notified.contains(parentReply.getUserId())) {
            writer.insertInteraction(parentReply.getUserId(), sender, "REPLY",
                    sender.getUsername() + " 回复了你的评论", preview, post.getId(), reply.getId());
            notified.add(parentReply.getUserId());
        }

        Matcher matcher = MENTION_PATTERN.matcher(content);
        while (matcher.find()) {
            String mentionedName = matcher.group(1);
            if (mentionedName.equals(sender.getUsername())) {
                continue;
            }
            User mentioned = userMapper.findByUsername(mentionedName);
            if (mentioned != null && !notified.contains(mentioned.getId())) {
                writer.insertInteraction(mentioned.getId(), sender, "MENTION",
                        sender.getUsername() + " 在回复中提到了你", preview, post.getId(), reply.getId());
                notified.add(mentioned.getId());
            }
        }
    }
}
