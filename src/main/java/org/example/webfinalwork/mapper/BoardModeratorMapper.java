package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BoardModeratorMapper {

    @Select("SELECT COUNT(*) FROM board_moderators WHERE board_id = #{boardId} AND user_id = #{userId}")
    int countByBoardAndUser(@Param("boardId") Long boardId, @Param("userId") Long userId);

    @Select("SELECT u.username FROM board_moderators bm " +
            "INNER JOIN users u ON bm.user_id = u.id WHERE bm.board_id = #{boardId} ORDER BY u.username")
    List<String> findUsernamesByBoardId(Long boardId);

    @Delete("DELETE FROM board_moderators WHERE board_id = #{boardId}")
    int deleteByBoardId(Long boardId);

    @Insert("INSERT INTO board_moderators(board_id, user_id) VALUES(#{boardId}, #{userId})")
    int insert(@Param("boardId") Long boardId, @Param("userId") Long userId);
}
