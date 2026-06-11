package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.BoardBan;

import java.util.List;

@Mapper
public interface BoardBanMapper {

    @Insert("INSERT INTO board_bans(board_id, user_id, banned_by, reason) " +
            "VALUES(#{boardId}, #{userId}, #{bannedBy}, #{reason})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(BoardBan ban);

    @Delete("DELETE FROM board_bans WHERE board_id = #{boardId} AND user_id = #{userId}")
    int delete(@Param("boardId") Long boardId, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM board_bans WHERE board_id = #{boardId} AND user_id = #{userId}")
    int countByBoardAndUser(@Param("boardId") Long boardId, @Param("userId") Long userId);

    @Select("SELECT board_id FROM board_bans WHERE user_id = #{userId}")
    List<Long> findBoardIdsByUserId(Long userId);

    @Select("SELECT b.*, u.username, bd.name AS board_name, op.username AS banned_by_name " +
            "FROM board_bans b " +
            "JOIN users u ON b.user_id = u.id " +
            "JOIN boards bd ON b.board_id = bd.id " +
            "JOIN users op ON b.banned_by = op.id " +
            "WHERE b.board_id = #{boardId} ORDER BY b.created_at DESC")
    List<BoardBan> findByBoardId(Long boardId);
}
