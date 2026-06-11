package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.UserReward;

import java.util.List;

@Mapper
public interface UserRewardMapper {

    @Insert("INSERT INTO user_rewards(user_id, item_id, item_type, item_name, effect_key, quantity, equipped, order_id) " +
            "VALUES(#{userId}, #{itemId}, #{itemType}, #{itemName}, #{effectKey}, #{quantity}, #{equipped}, #{orderId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserReward reward);

    @Select("SELECT * FROM user_rewards WHERE id = #{id}")
    UserReward findById(Long id);

    @Select("SELECT * FROM user_rewards WHERE user_id = #{userId} ORDER BY equipped DESC, created_at DESC")
    List<UserReward> findByUserId(Long userId);

    @Select("SELECT * FROM user_rewards ORDER BY id")
    List<UserReward> findAll();

    @Select("SELECT COUNT(*) FROM user_rewards WHERE user_id = #{userId} AND item_id = #{itemId}")
    int countByUserAndItem(@Param("userId") Long userId, @Param("itemId") Long itemId);

    @Select("SELECT item_id FROM user_rewards WHERE user_id = #{userId}")
    List<Long> findOwnedItemIds(Long userId);

    @Update("UPDATE user_rewards SET equipped = 0 WHERE user_id = #{userId} AND item_type = #{itemType}")
    int clearEquippedByType(@Param("userId") Long userId, @Param("itemType") String itemType);

    @Update("UPDATE user_rewards SET equipped = #{equipped} WHERE id = #{id}")
    int updateEquipped(@Param("id") Long id, @Param("equipped") int equipped);

    @Update("UPDATE user_rewards SET item_id = #{itemId}, item_type = #{itemType}, " +
            "item_name = #{itemName}, effect_key = #{effectKey} WHERE id = #{id}")
    int updateMetadata(UserReward reward);
}
