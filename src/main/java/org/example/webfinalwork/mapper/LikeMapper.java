package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.Like;

@Mapper
public interface LikeMapper {

    @Insert("INSERT INTO likes(user_id, post_id) VALUES(#{userId}, #{postId})")
    int insert(Like like);

    @Delete("DELETE FROM likes WHERE user_id = #{userId} AND post_id = #{postId}")
    int delete(@Param("userId") Long userId, @Param("postId") Long postId);

    @Delete("DELETE FROM likes WHERE post_id = #{postId}")
    int deleteByPostId(Long postId);

    @Select("SELECT COUNT(*) FROM likes WHERE post_id = #{postId}")
    int countByPostId(Long postId);

    @Select("SELECT * FROM likes WHERE user_id = #{userId} AND post_id = #{postId}")
    Like findByUserAndPost(@Param("userId") Long userId, @Param("postId") Long postId);
}