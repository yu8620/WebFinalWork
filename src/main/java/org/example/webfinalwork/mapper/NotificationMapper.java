package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.Notification;

import java.util.List;

@Mapper
public interface NotificationMapper {

    @Insert("INSERT INTO notifications(user_id, sender_id, sender_name, type, title, content, post_id, reply_id) " +
            "VALUES(#{userId}, #{senderId}, #{senderName}, #{type}, #{title}, #{content}, #{postId}, #{replyId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Notification notification);

    @Select("SELECT n.*, p.title AS postTitle FROM notifications n " +
            "LEFT JOIN posts p ON n.post_id = p.id " +
            "WHERE n.user_id = #{userId} ORDER BY n.created_at DESC")
    List<Notification> findByUserId(Long userId);

    @Select("SELECT COUNT(*) FROM notifications WHERE user_id = #{userId} AND is_read = 0 AND type != 'AUDIT_PENDING'")
    int countUnread(Long userId);

    @Update("UPDATE notifications SET is_read = 1 WHERE id = #{id} AND user_id = #{userId}")
    int markAsRead(@Param("id") Long id, @Param("userId") Long userId);

    @Update("UPDATE notifications SET is_read = 1 WHERE user_id = #{userId}")
    int markAllAsRead(Long userId);

    @Delete("DELETE FROM notifications WHERE post_id = #{postId}")
    int deleteByPostId(Long postId);

    @Delete("DELETE FROM notifications WHERE reply_id = #{replyId}")
    int deleteByReplyId(Long replyId);

    @Select("SELECT n.*, p.title AS postTitle FROM notifications n " +
            "LEFT JOIN posts p ON n.post_id = p.id " +
            "WHERE n.user_id = #{userId} AND n.type = #{type} ORDER BY n.created_at DESC")
    List<Notification> findByUserIdAndType(@Param("userId") Long userId, @Param("type") String type);

    @Update("UPDATE notifications SET is_read = 1 WHERE user_id = #{userId} AND type = 'AUDIT_PENDING' AND post_id = #{postId}")
    int markAuditPendingRead(@Param("userId") Long userId, @Param("postId") Long postId);

    @Update("UPDATE notifications SET is_read = 1 WHERE type = 'AUDIT_PENDING' AND post_id = #{postId}")
    int markAllAuditPendingReadByPost(Long postId);

    /** post_id 复用存储 appealId */
    @Update("UPDATE notifications SET is_read = 1 WHERE type = 'APPEAL_PENDING' AND post_id = #{appealId}")
    int markAllAppealPendingReadByAppealId(Long appealId);

    @Update("UPDATE notifications SET is_read = 1 WHERE type = 'BOARD_BAN_APPEAL_PENDING' AND post_id = #{appealId}")
    int markAllBoardBanAppealPendingReadByAppealId(Long appealId);
}
