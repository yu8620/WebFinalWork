package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.BoardBanAppeal;

import java.util.List;

@Mapper
public interface BoardBanAppealMapper {

    @Insert("INSERT INTO board_ban_appeals(board_id, user_id, content, image_urls, status) " +
            "VALUES(#{boardId}, #{userId}, #{content}, #{imageUrls}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(BoardBanAppeal appeal);

    @Select("SELECT a.*, u.username, b.name AS board_name FROM board_ban_appeals a " +
            "JOIN users u ON a.user_id = u.id " +
            "JOIN boards b ON a.board_id = b.id WHERE a.id = #{id}")
    BoardBanAppeal findById(Long id);

    @Select("SELECT a.*, u.username, b.name AS board_name FROM board_ban_appeals a " +
            "JOIN users u ON a.user_id = u.id " +
            "JOIN boards b ON a.board_id = b.id " +
            "WHERE a.board_id = #{boardId} AND a.user_id = #{userId} " +
            "ORDER BY a.created_at DESC LIMIT 1")
    BoardBanAppeal findLatestByBoardAndUser(@Param("boardId") Long boardId, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM board_ban_appeals WHERE board_id = #{boardId} AND user_id = #{userId} AND status = 0")
    int countPendingByBoardAndUser(@Param("boardId") Long boardId, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM board_ban_appeals WHERE board_id = #{boardId} AND status = 0")
    int countPendingByBoard(Long boardId);

    @Select("<script>SELECT a.*, u.username, b.name AS board_name FROM board_ban_appeals a " +
            "JOIN users u ON a.user_id = u.id " +
            "JOIN boards b ON a.board_id = b.id WHERE a.board_id = #{boardId} " +
            "<if test='status != null'> AND a.status = #{status}</if>" +
            " ORDER BY CASE WHEN a.status = 0 THEN 0 ELSE 1 END, a.created_at DESC " +
            "LIMIT #{limit} OFFSET #{offset}</script>")
    List<BoardBanAppeal> findByBoardPaged(@Param("boardId") Long boardId,
                                          @Param("status") Integer status,
                                          @Param("offset") int offset,
                                          @Param("limit") int limit);

    @Select("<script>SELECT COUNT(*) FROM board_ban_appeals WHERE board_id = #{boardId} " +
            "<if test='status != null'> AND status = #{status}</if></script>")
    int countByBoard(@Param("boardId") Long boardId, @Param("status") Integer status);

    @Update("UPDATE board_ban_appeals SET status = #{status}, reviewer_id = #{reviewerId}, " +
            "reviewer_note = #{reviewerNote}, reviewed_at = NOW() " +
            "WHERE id = #{id} AND status = 0")
    int review(@Param("id") Long id,
               @Param("status") int status,
               @Param("reviewerId") Long reviewerId,
               @Param("reviewerNote") String reviewerNote);
}
