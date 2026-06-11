package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.ReplyLike;

import java.util.List;

@Mapper
public interface ReplyLikeMapper {

    @Insert("INSERT INTO reply_likes(user_id, reply_id) VALUES(#{userId}, #{replyId})")
    int insert(ReplyLike replyLike);

    @Delete("DELETE FROM reply_likes WHERE user_id = #{userId} AND reply_id = #{replyId}")
    int delete(@Param("userId") Long userId, @Param("replyId") Long replyId);

    @Select("SELECT * FROM reply_likes WHERE user_id = #{userId} AND reply_id = #{replyId}")
    ReplyLike findByUserAndReply(@Param("userId") Long userId, @Param("replyId") Long replyId);

    @Select("SELECT rl.reply_id FROM reply_likes rl " +
            "INNER JOIN replies r ON rl.reply_id = r.id " +
            "WHERE rl.user_id = #{userId} AND r.post_id = #{postId}")
    List<Long> findReplyIdsByUserAndPost(@Param("userId") Long userId, @Param("postId") Long postId);
}
