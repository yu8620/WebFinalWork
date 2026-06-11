package org.example.webfinalwork.service.point;

import org.example.webfinalwork.common.PageResult;
import org.example.webfinalwork.common.PointRuleCodes;
import org.example.webfinalwork.entity.ShopItem;
import org.example.webfinalwork.entity.ShopOrder;
import org.example.webfinalwork.mapper.ShopItemMapper;
import org.example.webfinalwork.mapper.ShopOrderMapper;
import org.example.webfinalwork.service.RewardWarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class ShopService {

    @Autowired
    private ShopItemMapper shopItemMapper;

    @Autowired
    private ShopOrderMapper shopOrderMapper;

    @Autowired
    private PointLedgerService pointLedgerService;

    @Autowired
    private RewardWarehouseService rewardWarehouseService;

    @Value("${bbs.page-size:10}")
    private int defaultPageSize;

    public List<ShopItem> listShopItems() {
        return shopItemMapper.findOnSale();
    }

    public List<ShopItem> listShopItemsForAdmin() {
        return shopItemMapper.findAll();
    }

    @Transactional
    public ShopOrder redeem(Long userId, Long itemId, int quantity) {
        if (quantity < 1 || quantity > 10) {
            throw new IllegalArgumentException("兑换数量须在 1～10 之间");
        }
        ShopItem item = shopItemMapper.findById(itemId);
        if (item == null || item.getStatus() == null || item.getStatus() != 1) {
            throw new IllegalArgumentException("商品不存在或已下架");
        }
        rewardWarehouseService.validateRedeem(userId, item, quantity);
        int price = item.getPrice() != null ? item.getPrice() : 0;
        int total = price * quantity;
        if (item.getStock() != null && item.getStock() >= 0) {
            if (item.getStock() < quantity) {
                throw new IllegalArgumentException("库存不足");
            }
            if (shopItemMapper.decreaseStock(itemId, quantity) <= 0) {
                throw new IllegalArgumentException("库存不足");
            }
        }

        pointLedgerService.changePoints(userId, PointRuleCodes.SHOP_REDEEM, -total, "SHOP_ITEM", itemId,
                "兑换「" + item.getName() + "」x" + quantity);

        ShopOrder order = new ShopOrder();
        order.setUserId(userId);
        order.setItemId(itemId);
        order.setItemName(item.getName());
        order.setUnitPrice(price);
        order.setQuantity(quantity);
        order.setTotalPoints(total);
        order.setStatus(1);
        shopOrderMapper.insert(order);
        rewardWarehouseService.grantFromRedeem(userId, item, quantity, order.getId());
        return order;
    }

    public Set<Long> ownedShopItemIds(Long userId) {
        return rewardWarehouseService.ownedItemIds(userId);
    }

    public PageResult<ShopOrder> listOrders(Long userId, int page) {
        int pageSize = defaultPageSize;
        int safePage = Math.max(page, 1);
        int total = shopOrderMapper.countByUserId(userId);
        int offset = (safePage - 1) * pageSize;
        return PageResult.of(shopOrderMapper.findByUserIdPaged(userId, offset, pageSize),
                safePage, pageSize, total);
    }

    @Transactional
    public void saveShopItem(ShopItem item) {
        if (item.getName() == null || item.getName().isBlank()) {
            throw new IllegalArgumentException("商品名称不能为空");
        }
        if (item.getPrice() == null || item.getPrice() < 1) {
            throw new IllegalArgumentException("商品价格至少 1 积分");
        }
        if (item.getStock() == null) {
            item.setStock(-1);
        }
        if (item.getStatus() == null) {
            item.setStatus(1);
        }
        if (item.getSortOrder() == null) {
            item.setSortOrder(0);
        }
        if (item.getItemType() == null || item.getItemType().isBlank()) {
            item.setItemType(org.example.webfinalwork.common.ShopItemTypes.GENERIC);
        }
        if (item.getId() == null) {
            shopItemMapper.insert(item);
        } else {
            shopItemMapper.update(item);
        }
    }

    public void toggleShopItem(Long itemId) {
        ShopItem item = shopItemMapper.findById(itemId);
        if (item == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        int next = item.getStatus() != null && item.getStatus() == 1 ? 0 : 1;
        shopItemMapper.updateStatus(itemId, next);
    }
}
