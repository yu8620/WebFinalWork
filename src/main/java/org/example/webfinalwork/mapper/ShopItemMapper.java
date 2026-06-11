package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.ShopItem;

import java.util.List;

@Mapper
public interface ShopItemMapper {

    @Select("SELECT * FROM shop_items WHERE status = 1 ORDER BY sort_order, id")
    List<ShopItem> findOnSale();

    @Select("SELECT * FROM shop_items ORDER BY sort_order, id")
    List<ShopItem> findAll();

    @Select("SELECT * FROM shop_items WHERE id = #{id}")
    ShopItem findById(Long id);

    @Select("SELECT * FROM shop_items WHERE name = #{name} LIMIT 1")
    ShopItem findByName(String name);

    @Insert("INSERT INTO shop_items(name, description, image_url, item_type, effect_key, price, stock, status, sort_order) " +
            "VALUES(#{name}, #{description}, #{imageUrl}, #{itemType}, #{effectKey}, #{price}, #{stock}, #{status}, #{sortOrder})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ShopItem item);

    @Update("UPDATE shop_items SET name = #{name}, description = #{description}, image_url = #{imageUrl}, " +
            "item_type = #{itemType}, effect_key = #{effectKey}, price = #{price}, stock = #{stock}, " +
            "status = #{status}, sort_order = #{sortOrder} WHERE id = #{id}")
    int update(ShopItem item);

    @Update("UPDATE shop_items SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") int status);

    @Update("UPDATE shop_items SET stock = stock - #{quantity} WHERE id = #{id} AND stock >= #{quantity}")
    int decreaseStock(@Param("id") Long id, @Param("quantity") int quantity);
}
