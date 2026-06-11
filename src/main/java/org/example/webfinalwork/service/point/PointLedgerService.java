package org.example.webfinalwork.service.point;

import org.example.webfinalwork.common.PageResult;
import org.example.webfinalwork.common.PointRuleCodes;
import org.example.webfinalwork.entity.PointRecord;
import org.example.webfinalwork.entity.PointRule;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.PointRecordMapper;
import org.example.webfinalwork.mapper.PointRuleMapper;
import org.example.webfinalwork.mapper.UserMapper;
import org.example.webfinalwork.service.ExperienceService;
import org.example.webfinalwork.support.PointRuleLabels;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PointLedgerService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PointRuleMapper pointRuleMapper;

    @Autowired
    private PointRecordMapper pointRecordMapper;

    @Autowired
    private ExperienceService experienceService;

    @Value("${bbs.page-size:10}")
    private int defaultPageSize;

    public int getBalance(Long userId) {
        User user = userMapper.findById(userId);
        return user != null && user.getPoints() != null ? user.getPoints() : 0;
    }

    public List<PointRule> listRules() {
        repairRuleLabelsIfNeeded();
        return decorateRules(pointRuleMapper.findAll());
    }

    private List<PointRule> decorateRules(List<PointRule> rules) {
        for (PointRule rule : rules) {
            if (PointRuleLabels.isGarbled(rule.getRuleName())) {
                rule.setRuleName(PointRuleLabels.name(rule.getRuleCode()));
            }
            if (PointRuleLabels.isGarbled(rule.getDescription())) {
                rule.setDescription(PointRuleLabels.description(rule.getRuleCode()));
            }
        }
        return rules;
    }

    void decorateRecord(PointRecord record) {
        if (record == null) {
            return;
        }
        if (PointRuleLabels.isGarbled(record.getRuleName())) {
            record.setRuleName(PointRuleLabels.name(record.getRuleCode()));
        }
    }

    @Transactional
    public void repairRuleLabelsIfNeeded() {
        for (PointRule rule : pointRuleMapper.findAll()) {
            if (PointRuleLabels.isGarbled(rule.getRuleName())
                    || PointRuleLabels.isGarbled(rule.getDescription())) {
                rule.setRuleName(PointRuleLabels.name(rule.getRuleCode()));
                rule.setDescription(PointRuleLabels.description(rule.getRuleCode()));
                pointRuleMapper.update(rule);
            }
        }
    }

    public Map<String, String> ruleNameMap() {
        Map<String, String> map = new HashMap<>();
        for (PointRule rule : pointRuleMapper.findAll()) {
            map.put(rule.getRuleCode(), rule.getRuleName());
        }
        return map;
    }

    public int resolveRulePoints(String ruleCode, int fallback) {
        PointRule rule = pointRuleMapper.findByCode(ruleCode);
        if (rule == null || rule.getEnabled() == null || rule.getEnabled() != 1) {
            return fallback;
        }
        return rule.getPoints() != null ? rule.getPoints() : fallback;
    }

    public boolean isRuleEnabled(String ruleCode) {
        PointRule rule = pointRuleMapper.findByCode(ruleCode);
        return rule != null && rule.getEnabled() != null && rule.getEnabled() == 1;
    }

    @Transactional
    public int changePoints(Long userId, String ruleCode, int amount,
                            String refType, Long refId, String remark) {
        if (userId == null || amount == 0) {
            return getBalance(userId);
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        int current = user.getPoints() != null ? user.getPoints() : 0;
        int newBalance = current + amount;
        if (newBalance < 0) {
            throw new IllegalArgumentException("积分不足");
        }
        userMapper.addPoints(userId, amount);

        PointRecord record = new PointRecord();
        record.setUserId(userId);
        record.setRuleCode(ruleCode);
        record.setAmount(amount);
        record.setBalanceAfter(newBalance);
        record.setRefType(refType);
        record.setRefId(refId);
        record.setRemark(remark);
        pointRecordMapper.insert(record);
        return newBalance;
    }

    @Transactional
    public void grantRegister(Long userId) {
        if (!isRuleEnabled(PointRuleCodes.REGISTER)) {
            return;
        }
        int points = resolveRulePoints(PointRuleCodes.REGISTER, 100);
        changePoints(userId, PointRuleCodes.REGISTER, points, "USER", userId, "新用户注册奖励");
    }

    @Transactional
    public void rewardPostApproved(Long authorId, Long postId) {
        experienceService.rewardPostApproved(authorId, postId);
        if (!isRuleEnabled(PointRuleCodes.POST_APPROVED)) {
            return;
        }
        int points = resolveRulePoints(PointRuleCodes.POST_APPROVED, 3);
        changePoints(authorId, PointRuleCodes.POST_APPROVED, points, "POST", postId, "帖子审核通过奖励");
    }

    @Transactional
    public void rewardReplyCreate(Long userId, Long replyId) {
        experienceService.rewardReplyCreate(userId, replyId);
        if (!isRuleEnabled(PointRuleCodes.REPLY_CREATE)) {
            return;
        }
        if (hasReplyRewardToday(userId)) {
            return;
        }
        int points = resolveRulePoints(PointRuleCodes.REPLY_CREATE, 1);
        changePoints(userId, PointRuleCodes.REPLY_CREATE, points, "REPLY", replyId, "每日首次回复奖励");
    }

    public boolean hasReplyRewardToday(Long userId) {
        if (userId == null) {
            return false;
        }
        return pointRecordMapper.countByUserRuleOnDate(userId, PointRuleCodes.REPLY_CREATE, LocalDate.now()) > 0;
    }

    @Transactional
    public void reserveBounty(Long userId, Long postId, int amount) {
        if (amount <= 0) {
            return;
        }
        changePoints(userId, PointRuleCodes.BOUNTY_RESERVE, -amount, "POST", postId,
                "发帖悬赏预扣 " + amount + " 积分");
    }

    @Transactional
    public void refundBounty(Long userId, Long postId, int amount) {
        if (amount <= 0) {
            return;
        }
        changePoints(userId, PointRuleCodes.BOUNTY_REFUND, amount, "POST", postId,
                "悬赏退还 " + amount + " 积分");
    }

    @Transactional
    public void rewardBounty(Long userId, Long replyId, int amount) {
        if (amount <= 0) {
            return;
        }
        changePoints(userId, PointRuleCodes.BOUNTY_REWARD, amount, "REPLY", replyId,
                "求助采纳奖励 " + amount + " 积分");
    }

    @Transactional
    public void adjustBountyDelta(Long userId, Long postId, int delta) {
        if (delta == 0) {
            return;
        }
        String remark = delta > 0
                ? "编辑帖子增加悬赏预扣 " + delta + " 积分"
                : "编辑帖子减少悬赏退还 " + (-delta) + " 积分";
        changePoints(userId, PointRuleCodes.BOUNTY_RESERVE, -delta, "POST", postId, remark);
    }

    @Transactional
    public void setPointsByAdmin(Long userId, int targetPoints, String remark) {
        int current = getBalance(userId);
        int delta = targetPoints - current;
        if (delta != 0) {
            changePoints(userId, PointRuleCodes.ADMIN_ADJUST, delta, "ADMIN", userId, remark);
        }
    }

    public PageResult<PointRecord> listRecords(Long userId, int page) {
        int pageSize = defaultPageSize;
        int safePage = Math.max(page, 1);
        int total = pointRecordMapper.countByUserId(userId);
        int offset = (safePage - 1) * pageSize;
        List<PointRecord> items = pointRecordMapper.findByUserIdPaged(userId, offset, pageSize);
        items.forEach(this::decorateRecord);
        return PageResult.of(items, safePage, pageSize, total);
    }

    public List<User> leaderboard(int limit) {
        return userMapper.findLeaderboard(Math.min(Math.max(limit, 1), 50));
    }

    public int userRank(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null || "ADMIN".equals(user.getRole())) {
            return 0;
        }
        int points = user.getPoints() != null ? user.getPoints() : 0;
        return userMapper.countRankAbove(userId, points);
    }

    @Transactional
    public void updateRule(PointRule rule) {
        if (rule == null || rule.getId() == null) {
            throw new IllegalArgumentException("规则不存在");
        }
        if (rule.getRuleName() == null || rule.getRuleName().isBlank()) {
            throw new IllegalArgumentException("规则名称不能为空");
        }
        if (rule.getPoints() == null) {
            rule.setPoints(0);
        }
        pointRuleMapper.update(rule);
    }
}
