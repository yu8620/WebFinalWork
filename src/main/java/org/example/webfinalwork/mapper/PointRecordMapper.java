package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.PointRecord;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface PointRecordMapper {

    @Insert("INSERT INTO point_records(user_id, rule_code, amount, balance_after, ref_type, ref_id, remark) " +
            "VALUES(#{userId}, #{ruleCode}, #{amount}, #{balanceAfter}, #{refType}, #{refId}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PointRecord record);

    @Select("SELECT r.*, pr.rule_name FROM point_records r " +
            "LEFT JOIN point_rules pr ON r.rule_code = pr.rule_code " +
            "WHERE r.user_id = #{userId} ORDER BY r.created_at DESC " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<PointRecord> findByUserIdPaged(@Param("userId") Long userId,
                                        @Param("offset") int offset,
                                        @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM point_records WHERE user_id = #{userId}")
    int countByUserId(Long userId);

    @Select("SELECT COUNT(*) FROM point_records WHERE user_id = #{userId} AND rule_code = #{ruleCode} " +
            "AND DATE(created_at) = #{date}")
    int countByUserRuleOnDate(@Param("userId") Long userId,
                              @Param("ruleCode") String ruleCode,
                              @Param("date") LocalDate date);
}
