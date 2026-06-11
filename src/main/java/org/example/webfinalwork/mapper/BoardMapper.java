package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.Board;

import java.util.List;

@Mapper
public interface BoardMapper {
    
    String BOARD_SELECT = "SELECT b.*, u.username AS owner_username FROM boards b " +
            "LEFT JOIN users u ON b.owner_id = u.id ";

    @Select(BOARD_SELECT + "ORDER BY b.id")
    List<Board> findAll();

    @Select(BOARD_SELECT + "WHERE b.id = #{id}")
    Board findById(Long id);

    @Select(BOARD_SELECT + "WHERE b.owner_id = #{ownerId} LIMIT 1")
    Board findByOwnerId(Long ownerId);

    @Insert("INSERT INTO boards(name, description, owner_id) VALUES(#{name}, #{description}, #{ownerId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Board board);

    @Update("UPDATE boards SET name = #{name}, description = #{description}, owner_id = #{ownerId} WHERE id = #{id}")
    int update(Board board);
    
    @Delete("DELETE FROM boards WHERE id = #{id}")
    int delete(Long id);
}