package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.PointRule;

import java.util.List;

@Mapper
public interface PointRuleMapper {

    @Select("SELECT * FROM point_rules ORDER BY id")
    List<PointRule> findAll();

    @Select("SELECT * FROM point_rules WHERE rule_code = #{ruleCode}")
    PointRule findByCode(String ruleCode);

    @Select("SELECT * FROM point_rules WHERE id = #{id}")
    PointRule findById(Long id);

    @Update("UPDATE point_rules SET rule_name = #{ruleName}, points = #{points}, " +
            "description = #{description}, enabled = #{enabled} WHERE id = #{id}")
    int update(PointRule rule);
}
