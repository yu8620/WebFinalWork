package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.BanAppeal;

import java.util.List;

@Mapper
public interface BanAppealMapper {

    @Insert("INSERT INTO ban_appeals(user_id, content, image_urls, status) " +
            "VALUES(#{userId}, #{content}, #{imageUrls}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(BanAppeal appeal);

    @Select("SELECT a.*, u.username FROM ban_appeals a " +
            "JOIN users u ON a.user_id = u.id WHERE a.id = #{id}")
    BanAppeal findById(Long id);

    @Select("SELECT a.*, u.username FROM ban_appeals a " +
            "JOIN users u ON a.user_id = u.id WHERE a.user_id = #{userId} " +
            "ORDER BY a.created_at DESC LIMIT 1")
    BanAppeal findLatestByUserId(Long userId);

    @Select("SELECT COUNT(*) FROM ban_appeals WHERE user_id = #{userId} AND status = 0")
    int countPendingByUserId(Long userId);

    @Select("SELECT COUNT(*) FROM ban_appeals WHERE status = 0")
    int countPending();

    @Select("<script>SELECT a.*, u.username FROM ban_appeals a " +
            "JOIN users u ON a.user_id = u.id WHERE 1=1 " +
            "<if test='status != null'> AND a.status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'>" +
            " AND u.username LIKE CONCAT('%',#{keyword},'%')" +
            "</if>" +
            " ORDER BY CASE WHEN a.status = 0 THEN 0 ELSE 1 END, a.created_at DESC " +
            "LIMIT #{limit} OFFSET #{offset}</script>")
    List<BanAppeal> findAdminPaged(@Param("keyword") String keyword,
                                   @Param("status") Integer status,
                                   @Param("offset") int offset,
                                   @Param("limit") int limit);

    @Select("<script>SELECT COUNT(*) FROM ban_appeals a " +
            "JOIN users u ON a.user_id = u.id WHERE 1=1 " +
            "<if test='status != null'> AND a.status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'>" +
            " AND u.username LIKE CONCAT('%',#{keyword},'%')" +
            "</if></script>")
    int countAdmin(@Param("keyword") String keyword, @Param("status") Integer status);

    @Update("UPDATE ban_appeals SET status = #{status}, admin_id = #{adminId}, " +
            "admin_note = #{adminNote}, reviewed_at = NOW() WHERE id = #{id} AND status = 0")
    int review(@Param("id") Long id,
               @Param("status") int status,
               @Param("adminId") Long adminId,
               @Param("adminNote") String adminNote);
}
