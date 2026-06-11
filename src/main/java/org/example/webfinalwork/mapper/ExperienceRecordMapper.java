package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.ExperienceRecord;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ExperienceRecordMapper {

    @Insert("INSERT INTO experience_records(user_id, rule_code, amount, balance_after, level_after, ref_type, ref_id, remark) " +
            "VALUES(#{userId}, #{ruleCode}, #{amount}, #{balanceAfter}, #{levelAfter}, #{refType}, #{refId}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ExperienceRecord record);

    @Select("SELECT COUNT(*) FROM experience_records WHERE user_id = #{userId} AND rule_code = #{ruleCode} " +
            "AND DATE(created_at) = #{date}")
    int countByUserRuleOnDate(@Param("userId") Long userId,
                              @Param("ruleCode") String ruleCode,
                              @Param("date") LocalDate date);

    @Select("SELECT * FROM experience_records WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit}")
    List<ExperienceRecord> findRecentByUser(@Param("userId") Long userId, @Param("limit") int limit);
}
