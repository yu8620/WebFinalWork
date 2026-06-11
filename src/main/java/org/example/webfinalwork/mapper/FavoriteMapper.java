package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.Favorite;

import java.util.List;

@Mapper
public interface FavoriteMapper {

    @Insert("INSERT INTO favorites(user_id, post_id) VALUES(#{userId}, #{postId})")
    int insert(Favorite favorite);

    @Delete("DELETE FROM favorites WHERE user_id = #{userId} AND post_id = #{postId}")
    int delete(@Param("userId") Long userId, @Param("postId") Long postId);

    @Delete("DELETE FROM favorites WHERE post_id = #{postId}")
    int deleteByPostId(Long postId);

    @Select("SELECT f.*, p.title as postTitle FROM favorites f " +
            "LEFT JOIN posts p ON f.post_id = p.id " +
            "WHERE f.user_id = #{userId} ORDER BY f.created_at DESC")
    List<Favorite> findByUserId(Long userId);

    @Select("SELECT COUNT(*) FROM favorites WHERE post_id = #{postId}")
    int countByPostId(Long postId);

    @Select("SELECT * FROM favorites WHERE user_id = #{userId} AND post_id = #{postId}")
    Favorite findByUserAndPost(@Param("userId") Long userId, @Param("postId") Long postId);
}