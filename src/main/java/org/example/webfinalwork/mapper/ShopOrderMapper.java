package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.ShopOrder;

import java.util.List;

@Mapper
public interface ShopOrderMapper {

    @Insert("INSERT INTO shop_orders(user_id, item_id, item_name, unit_price, quantity, total_points, status) " +
            "VALUES(#{userId}, #{itemId}, #{itemName}, #{unitPrice}, #{quantity}, #{totalPoints}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ShopOrder order);

    @Select("SELECT * FROM shop_orders WHERE user_id = #{userId} ORDER BY created_at DESC " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<ShopOrder> findByUserIdPaged(@Param("userId") Long userId,
                                      @Param("offset") int offset,
                                      @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM shop_orders WHERE user_id = #{userId}")
    int countByUserId(Long userId);

    @Select("SELECT * FROM shop_orders WHERE id = #{id}")
    ShopOrder findById(Long id);

    @Select("SELECT o.* FROM shop_orders o " +
            "WHERE NOT EXISTS (SELECT 1 FROM user_rewards ur WHERE ur.order_id = o.id) " +
            "ORDER BY o.created_at")
    List<ShopOrder> findWithoutReward();
}
