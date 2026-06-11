package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.OperationLog;

import java.util.List;

@Mapper
public interface OperationLogMapper {

    @Insert("INSERT INTO operation_logs(user_id, username, operation_type, table_name, record_id, description, ip_address) " +
            "VALUES(#{userId}, #{username}, #{operationType}, #{tableName}, #{recordId}, #{description}, #{ipAddress})")
    int insert(OperationLog log);

    @Select("SELECT * FROM operation_logs ORDER BY created_at DESC LIMIT 100")
    List<OperationLog> findAll();

    @Select("<script>SELECT * FROM operation_logs WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            " AND (username LIKE CONCAT('%',#{keyword},'%') OR description LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "<if test='operationType != null and operationType != \"\"'> AND operation_type = #{operationType}</if>" +
            "<if test='tableName != null and tableName != \"\"'> AND table_name = #{tableName}</if>" +
            " ORDER BY created_at DESC LIMIT #{limit} OFFSET #{offset}</script>")
    List<OperationLog> findAdminPaged(@Param("keyword") String keyword,
                                      @Param("operationType") String operationType,
                                      @Param("tableName") String tableName,
                                      @Param("offset") int offset,
                                      @Param("limit") int limit);

    @Select("<script>SELECT COUNT(*) FROM operation_logs WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            " AND (username LIKE CONCAT('%',#{keyword},'%') OR description LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "<if test='operationType != null and operationType != \"\"'> AND operation_type = #{operationType}</if>" +
            "<if test='tableName != null and tableName != \"\"'> AND table_name = #{tableName}</if></script>")
    int countAdmin(@Param("keyword") String keyword,
                   @Param("operationType") String operationType,
                   @Param("tableName") String tableName);
}
