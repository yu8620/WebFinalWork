package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.Reply;

import java.util.List;

@Mapper
public interface ReplyMapper {

    @Select("SELECT r.*, u.username, u.avatar, u.avatar_frame, u.display_badge, pu.username AS reply_to_username " +
            "FROM replies r " +
            "LEFT JOIN users u ON r.user_id = u.id " +
            "LEFT JOIN replies pr ON r.parent_id = pr.id " +
            "LEFT JOIN users pu ON pr.user_id = pu.id " +
            "WHERE r.post_id = #{postId} " +
            "ORDER BY r.created_at ASC")
    List<Reply> findByPostId(Long postId);

    @Select("SELECT r.*, u.username, u.avatar, u.avatar_frame, u.display_badge, pu.username AS reply_to_username " +
            "FROM replies r " +
            "LEFT JOIN users u ON r.user_id = u.id " +
            "LEFT JOIN replies pr ON r.parent_id = pr.id " +
            "LEFT JOIN users pu ON pr.user_id = pu.id " +
            "WHERE r.id = #{id}")
    Reply findById(Long id);

    @Insert("INSERT INTO replies(post_id, user_id, parent_id, content) " +
            "VALUES(#{postId}, #{userId}, #{parentId}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Reply reply);

    @Update("UPDATE replies SET content = #{content} WHERE id = #{id}")
    int updateContent(@Param("id") Long id, @Param("content") String content);

    @Delete("DELETE FROM replies WHERE id = #{id}")
    int deleteById(Long id);

    @Select("SELECT id FROM replies WHERE parent_id = #{parentId}")
    List<Long> findChildIds(Long parentId);

    @Delete("DELETE FROM replies WHERE post_id = #{postId}")
    int deleteByPostId(Long postId);

    @Update("UPDATE replies SET is_adopted = 1, adopted_points = #{points} WHERE id = #{id}")
    int markAdopted(@Param("id") Long id, @Param("points") int points);

    @Update("UPDATE replies SET like_count = like_count + 1 WHERE id = #{replyId}")
    int increaseLikeCount(Long replyId);

    @Update("UPDATE replies SET like_count = GREATEST(like_count - 1, 0) WHERE id = #{replyId}")
    int decreaseLikeCount(Long replyId);
}
