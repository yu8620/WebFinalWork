package org.example.webfinalwork.service;

import org.example.webfinalwork.common.PageResult;
import org.example.webfinalwork.dto.SignInDashboard;
import org.example.webfinalwork.dto.SignInFeedItem;
import org.example.webfinalwork.entity.*;
import org.example.webfinalwork.service.point.PointLedgerService;
import org.example.webfinalwork.service.point.ShopService;
import org.example.webfinalwork.service.point.SignInService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** 积分模块门面：委托给账本、签到、商城子服务，对外 API 保持不变 */
@Service
public class PointService {

    @Autowired
    private PointLedgerService ledgerService;

    @Autowired
    private SignInService signInService;

    @Autowired
    private ShopService shopService;

    public int getBalance(Long userId) {
        return ledgerService.getBalance(userId);
    }

    public List<PointRule> listRules() {
        return ledgerService.listRules();
    }

    @Transactional
    public void repairRuleLabelsIfNeeded() {
        ledgerService.repairRuleLabelsIfNeeded();
    }

    public Map<String, String> ruleNameMap() {
        return ledgerService.ruleNameMap();
    }

    public int resolveRulePoints(String ruleCode, int fallback) {
        return ledgerService.resolveRulePoints(ruleCode, fallback);
    }

    public boolean isRuleEnabled(String ruleCode) {
        return ledgerService.isRuleEnabled(ruleCode);
    }

    @Transactional
    public int changePoints(Long userId, String ruleCode, int amount,
                            String refType, Long refId, String remark) {
        return ledgerService.changePoints(userId, ruleCode, amount, refType, refId, remark);
    }

    @Transactional
    public void grantRegister(Long userId) {
        ledgerService.grantRegister(userId);
    }

    @Transactional
    public void rewardPostApproved(Long authorId, Long postId) {
        ledgerService.rewardPostApproved(authorId, postId);
    }

    @Transactional
    public void rewardReplyCreate(Long userId, Long replyId) {
        ledgerService.rewardReplyCreate(userId, replyId);
    }

    public boolean hasReplyRewardToday(Long userId) {
        return ledgerService.hasReplyRewardToday(userId);
    }

    @Transactional
    public void reserveBounty(Long userId, Long postId, int amount) {
        ledgerService.reserveBounty(userId, postId, amount);
    }

    @Transactional
    public void refundBounty(Long userId, Long postId, int amount) {
        ledgerService.refundBounty(userId, postId, amount);
    }

    @Transactional
    public void rewardBounty(Long userId, Long replyId, int amount) {
        ledgerService.rewardBounty(userId, replyId, amount);
    }

    @Transactional
    public void adjustBountyDelta(Long userId, Long postId, int delta) {
        ledgerService.adjustBountyDelta(userId, postId, delta);
    }

    @Transactional
    public void setPointsByAdmin(Long userId, int targetPoints, String remark) {
        ledgerService.setPointsByAdmin(userId, targetPoints, remark);
    }

    public boolean hasSignedToday(Long userId) {
        return signInService.hasSignedToday(userId);
    }

    public SignIn findLatestSignIn(Long userId) {
        return signInService.findLatestSignIn(userId);
    }

    public int countTotalSignIns(Long userId) {
        return signInService.countTotalSignIns(userId);
    }

    public int currentStreak(Long userId) {
        return signInService.currentStreak(userId);
    }

    public SignInDashboard buildSignInDashboard(Long userId) {
        return signInService.buildSignInDashboard(userId);
    }

    public List<SignInFeedItem> recentSignFeed(int limit) {
        return signInService.recentSignFeed(limit);
    }

    public List<SignInFeedItem> signInRank(int limit) {
        return signInService.signInRank(limit);
    }

    @Transactional
    public SignIn signIn(Long userId) {
        return signInService.signIn(userId);
    }

    public int lastSignInXp(Long userId) {
        return signInService.lastSignInXp(userId);
    }

    public PageResult<PointRecord> listRecords(Long userId, int page) {
        return ledgerService.listRecords(userId, page);
    }

    public List<User> leaderboard(int limit) {
        return ledgerService.leaderboard(limit);
    }

    public int userRank(Long userId) {
        return ledgerService.userRank(userId);
    }

    public List<ShopItem> listShopItems() {
        return shopService.listShopItems();
    }

    public List<ShopItem> listShopItemsForAdmin() {
        return shopService.listShopItemsForAdmin();
    }

    @Transactional
    public ShopOrder redeem(Long userId, Long itemId, int quantity) {
        return shopService.redeem(userId, itemId, quantity);
    }

    public Set<Long> ownedShopItemIds(Long userId) {
        return shopService.ownedShopItemIds(userId);
    }

    public PageResult<ShopOrder> listOrders(Long userId, int page) {
        return shopService.listOrders(userId, page);
    }

    @Transactional
    public void updateRule(PointRule rule) {
        ledgerService.updateRule(rule);
    }

    @Transactional
    public void saveShopItem(ShopItem item) {
        shopService.saveShopItem(item);
    }

    public void toggleShopItem(Long itemId) {
        shopService.toggleShopItem(itemId);
    }
}
