package org.example.webfinalwork.service;

import org.example.webfinalwork.common.ShopItemTypes;
import org.example.webfinalwork.entity.ShopItem;
import org.example.webfinalwork.entity.ShopOrder;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.entity.UserReward;
import org.example.webfinalwork.mapper.ShopItemMapper;
import org.example.webfinalwork.mapper.ShopOrderMapper;
import org.example.webfinalwork.mapper.UserMapper;
import org.example.webfinalwork.mapper.UserRewardMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class RewardWarehouseService {

    @Autowired
    private UserRewardMapper userRewardMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ShopOrderMapper shopOrderMapper;

    @Autowired
    private ShopItemMapper shopItemMapper;

    public List<UserReward> listRewards(Long userId) {
        backfillMissingFromOrders();
        repairRewardMetadata();
        ensureDefaultBadgeDisplay(userId);
        return userRewardMapper.findByUserId(userId);
    }

    /** 拥有徽章但从未设置展示偏好时，默认展示第一枚（null=未设置，空串=用户主动隐藏） */
    private void ensureDefaultBadgeDisplay(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null || user.getDisplayBadge() != null) {
            return;
        }
        for (UserReward reward : userRewardMapper.findByUserId(userId)) {
            if (ShopItemTypes.BADGE.equals(reward.getItemType())
                    && reward.getEffectKey() != null && !reward.getEffectKey().isBlank()) {
                equipBadge(userId, reward.getId());
                break;
            }
        }
    }

    public Set<Long> ownedItemIds(Long userId) {
        backfillMissingFromOrders();
        repairRewardMetadata();
        return new HashSet<>(userRewardMapper.findOwnedItemIds(userId));
    }

    public boolean ownsItem(Long userId, Long itemId) {
        return userRewardMapper.countByUserAndItem(userId, itemId) > 0;
    }

    /** 补全历史兑换记录（迁移前兑换未入库的情况） */
    @Transactional
    public void backfillMissingFromOrders() {
        List<ShopOrder> pending = shopOrderMapper.findWithoutReward();
        for (ShopOrder order : pending) {
            ShopItem item = resolveShopItem(order);
            UserReward reward = new UserReward();
            reward.setUserId(order.getUserId());
            reward.setItemId(order.getItemId());
            reward.setItemType(item != null && item.getItemType() != null ? item.getItemType() : ShopItemTypes.GENERIC);
            reward.setItemName(order.getItemName());
            reward.setEffectKey(item != null ? item.getEffectKey() : null);
            reward.setQuantity(order.getQuantity() != null ? order.getQuantity() : 1);
            reward.setEquipped(0);
            reward.setOrderId(order.getId());
            userRewardMapper.insert(reward);

            if (ShopItemTypes.BADGE.equals(reward.getItemType()) && reward.getEffectKey() != null) {
                User user = userMapper.findById(order.getUserId());
                if (user != null && user.getDisplayBadge() == null) {
                    userRewardMapper.clearEquippedByType(order.getUserId(), ShopItemTypes.BADGE);
                    userRewardMapper.updateEquipped(reward.getId(), 1);
                    userMapper.updateDisplayBadge(order.getUserId(), reward.getEffectKey());
                }
            }
        }
    }

    public void validateRedeem(Long userId, ShopItem item, int quantity) {
        if (ShopItemTypes.AVATAR_FRAME.equals(item.getItemType())) {
            if (quantity != 1) {
                throw new IllegalArgumentException("头像框每次只能兑换 1 个");
            }
            if (ownsItem(userId, item.getId())) {
                throw new IllegalArgumentException("你已拥有该头像框，请前往奖励仓库装备");
            }
        }
        if (ShopItemTypes.BADGE.equals(item.getItemType())) {
            if (quantity != 1) {
                throw new IllegalArgumentException("纪念徽章每次只能兑换 1 个");
            }
            if (ownsItem(userId, item.getId())) {
                throw new IllegalArgumentException("你已拥有该纪念徽章");
            }
        }
    }

    @Transactional
    public void grantFromRedeem(Long userId, ShopItem item, int quantity, Long orderId) {
        UserReward reward = new UserReward();
        reward.setUserId(userId);
        reward.setItemId(item.getId());
        reward.setItemType(item.getItemType() != null ? item.getItemType() : ShopItemTypes.GENERIC);
        reward.setItemName(item.getName());
        reward.setEffectKey(item.getEffectKey());
        reward.setQuantity(quantity);
        reward.setEquipped(0);
        reward.setOrderId(orderId);
        userRewardMapper.insert(reward);
    }

    @Transactional
    public void equipAvatarFrame(Long userId, Long rewardId) {
        UserReward reward = requireReward(userId, rewardId, ShopItemTypes.AVATAR_FRAME);
        userRewardMapper.clearEquippedByType(userId, ShopItemTypes.AVATAR_FRAME);
        userRewardMapper.updateEquipped(rewardId, 1);
        userMapper.updateAvatarFrame(userId, reward.getEffectKey());
    }

    @Transactional
    public void unequipAvatarFrame(Long userId) {
        userRewardMapper.clearEquippedByType(userId, ShopItemTypes.AVATAR_FRAME);
        userMapper.updateAvatarFrame(userId, null);
    }

    @Transactional
    public void equipBadge(Long userId, Long rewardId) {
        UserReward reward = requireReward(userId, rewardId, ShopItemTypes.BADGE);
        userRewardMapper.clearEquippedByType(userId, ShopItemTypes.BADGE);
        userRewardMapper.updateEquipped(rewardId, 1);
        userMapper.updateDisplayBadge(userId, reward.getEffectKey());
    }

    @Transactional
    public void unequipBadge(Long userId) {
        userRewardMapper.clearEquippedByType(userId, ShopItemTypes.BADGE);
        userMapper.updateDisplayBadge(userId, "");
    }

    private UserReward requireReward(Long userId, Long rewardId, String expectedType) {
        UserReward reward = userRewardMapper.findById(rewardId);
        if (reward == null || !userId.equals(reward.getUserId())) {
            throw new IllegalArgumentException("奖励不存在");
        }
        if (!expectedType.equals(reward.getItemType())) {
            throw new IllegalArgumentException("该奖励不支持此操作");
        }
        if (reward.getEffectKey() == null || reward.getEffectKey().isBlank()) {
            throw new IllegalArgumentException("奖励数据异常");
        }
        return reward;
    }

    public String currentFrame(Long userId) {
        User user = userMapper.findById(userId);
        return user != null ? user.getAvatarFrame() : null;
    }

    public String currentBadge(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return null;
        }
        String badge = user.getDisplayBadge();
        return (badge != null && !badge.isBlank()) ? badge : null;
    }

    /** 商品改版后 item_id 可能变化，优先按订单商品名匹配 */
    private ShopItem resolveShopItem(ShopOrder order) {
        ShopItem item = order.getItemId() != null ? shopItemMapper.findById(order.getItemId()) : null;
        if (item == null || (order.getItemName() != null && !order.getItemName().equals(item.getName()))) {
            ShopItem byName = order.getItemName() != null ? shopItemMapper.findByName(order.getItemName()) : null;
            if (byName != null) {
                return byName;
            }
        }
        return item;
    }

    @Transactional
    public void repairRewardMetadata() {
        for (UserReward reward : userRewardMapper.findAll()) {
            if (reward.getOrderId() == null) {
                continue;
            }
            ShopOrder order = shopOrderMapper.findById(reward.getOrderId());
            if (order == null) {
                continue;
            }
            ShopItem item = resolveShopItem(order);
            if (item == null) {
                continue;
            }
            boolean changed = reward.getItemId() == null || !reward.getItemId().equals(item.getId())
                    || reward.getItemType() == null || !reward.getItemType().equals(item.getItemType())
                    || (item.getEffectKey() != null && !item.getEffectKey().equals(reward.getEffectKey()));
            if (changed) {
                reward.setItemId(item.getId());
                reward.setItemType(item.getItemType());
                reward.setEffectKey(item.getEffectKey());
                reward.setItemName(item.getName());
                userRewardMapper.updateMetadata(reward);
            }
        }
    }
}
