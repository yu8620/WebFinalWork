package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.BrowseHistory;

import java.util.List;

@Mapper
public interface BrowseHistoryMapper {

    @Insert("INSERT INTO browse_histories(user_id, post_id, post_title) " +
            "VALUES(#{userId}, #{postId}, #{postTitle})")
    int insert(BrowseHistory history);

    /**
     * 查询用户浏览历史（同一帖子只返回最新的一条记录）
     */
    @Select("SELECT bh.* FROM browse_histories bh " +
            "INNER JOIN (" +
            "   SELECT post_id, MAX(viewed_at) as max_time " +
            "   FROM browse_histories " +
            "   WHERE user_id = #{userId} " +
            "   GROUP BY post_id" +
            ") latest ON bh.post_id = latest.post_id AND bh.viewed_at = latest.max_time " +
            "WHERE bh.user_id = #{userId} " +
            "ORDER BY bh.viewed_at DESC LIMIT 20")
    List<BrowseHistory> findByUserId(Long userId);

    @Select("SELECT * FROM browse_histories WHERE user_id = #{userId} AND post_id = #{postId} LIMIT 1")
    BrowseHistory findByUserAndPost(@Param("userId") Long userId, @Param("postId") Long postId);

    @Update("UPDATE browse_histories SET viewed_at = NOW() WHERE user_id = #{userId} AND post_id = #{postId}")
    int updateViewedTime(@Param("userId") Long userId, @Param("postId") Long postId);

    /**
     * 插入或更新浏览记录（同一帖子只保留最新一条）
     */
    default int insertOrUpdate(BrowseHistory history) {
        BrowseHistory exist = findByUserAndPost(history.getUserId(), history.getPostId());
        if (exist != null) {
            return updateViewedTime(history.getUserId(), history.getPostId());
        } else {
            return insert(history);
        }
    }

    /**
     * 根据帖子ID删除浏览历史（用于删除帖子时清理外键）
     */
    @Delete("DELETE FROM browse_histories WHERE post_id = #{postId}")
    int deleteByPostId(Long postId);
}