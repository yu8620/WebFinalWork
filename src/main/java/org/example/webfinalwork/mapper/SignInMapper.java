package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.dto.SignInFeedItem;
import org.example.webfinalwork.entity.SignIn;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface SignInMapper {

    @Insert("INSERT INTO sign_ins(user_id, sign_date, points_awarded, streak_days) " +
            "VALUES(#{userId}, #{signDate}, #{pointsAwarded}, #{streakDays})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SignIn signIn);

    @Select("SELECT * FROM sign_ins WHERE user_id = #{userId} AND sign_date = #{signDate}")
    SignIn findByUserAndDate(@Param("userId") Long userId, @Param("signDate") LocalDate signDate);

    @Select("SELECT * FROM sign_ins WHERE user_id = #{userId} ORDER BY sign_date DESC LIMIT 1")
    SignIn findLatestByUserId(Long userId);

    @Select("SELECT COUNT(*) FROM sign_ins WHERE user_id = #{userId}")
    int countByUserId(Long userId);

    @Select("SELECT COUNT(*) FROM sign_ins WHERE sign_date = #{date}")
    int countByDate(LocalDate date);

    @Select("SELECT COALESCE(MAX(daily_cnt), 0) FROM (" +
            "SELECT COUNT(*) AS daily_cnt FROM sign_ins GROUP BY sign_date) t")
    int maxDailyCount();

    @Select("SELECT s.user_id AS userId, u.username, u.avatar, s.points_awarded AS pointsAwarded, " +
            "s.streak_days AS streakDays, s.created_at AS createdAt, " +
            "(SELECT COUNT(*) FROM sign_ins si WHERE si.user_id = s.user_id) AS totalDays " +
            "FROM sign_ins s JOIN users u ON s.user_id = u.id " +
            "ORDER BY s.created_at DESC LIMIT #{limit}")
    List<SignInFeedItem> findRecentFeed(@Param("limit") int limit);

    @Select("SELECT s.user_id AS userId, u.username, u.avatar, " +
            "COUNT(s.id) AS totalDays, MAX(s.created_at) AS createdAt, MAX(s.streak_days) AS streakDays " +
            "FROM sign_ins s JOIN users u ON s.user_id = u.id " +
            "WHERE u.status = 1 AND u.role != 'ADMIN' " +
            "GROUP BY s.user_id, u.username, u.avatar " +
            "ORDER BY totalDays DESC, s.user_id ASC LIMIT #{limit}")
    List<SignInFeedItem> findSignRank(@Param("limit") int limit);
}
