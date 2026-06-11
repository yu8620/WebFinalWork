package org.example.webfinalwork.service;

import org.example.webfinalwork.common.ExperienceRuleCodes;
import org.example.webfinalwork.dto.LevelProgress;
import org.example.webfinalwork.entity.ExperienceRecord;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.ExperienceRecordMapper;
import org.example.webfinalwork.mapper.UserMapper;
import org.example.webfinalwork.support.LevelCalculator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class ExperienceService {

    private static final int XP_SIGN_IN_BASE = 10;
    private static final int XP_SIGN_IN_STREAK = 3;
    private static final int XP_POST = 15;
    private static final int XP_REPLY = 5;
    private static final int XP_LIKE = 3;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ExperienceRecordMapper experienceRecordMapper;

    public int getExperience(Long userId) {
        User user = userMapper.findById(userId);
        return user != null && user.getExperience() != null ? user.getExperience() : 0;
    }

    public int getLevel(Long userId) {
        User user = userMapper.findById(userId);
        if (user != null && user.getUserLevel() != null && user.getUserLevel() > 0) {
            return user.getUserLevel();
        }
        return LevelCalculator.levelFromExp(getExperience(userId));
    }

    public java.util.List<ExperienceRecord> recentRecords(Long userId, int limit) {
        return experienceRecordMapper.findRecentByUser(userId, Math.min(Math.max(limit, 1), 20));
    }

    public LevelProgress buildLevelProgress(Long userId) {
        int exp = getExperience(userId);
        int level = getLevel(userId);
        int floor = LevelCalculator.cumulativeExpForLevel(level);
        boolean max = LevelCalculator.isMaxLevel(level);

        LevelProgress p = new LevelProgress();
        p.setLevel(level);
        p.setExperience(exp);
        p.setMaxLevel(max);
        p.setExpInLevel(exp - floor);

        if (max) {
            p.setExpNeeded(0);
            p.setNextLevel(level);
            p.setProgressPercent(100);
        } else {
            int next = level + 1;
            int ceiling = LevelCalculator.cumulativeExpForLevel(next);
            int needed = ceiling - floor;
            p.setNextLevel(next);
            p.setExpNeeded(needed);
            int inLevel = Math.max(0, exp - floor);
            p.setExpRemaining(Math.max(0, needed - inLevel));
            p.setProgressPercent(needed <= 0 ? 0 : Math.min(100, inLevel * 100 / needed));
        }
        return p;
    }

    public boolean hasXpRewardToday(Long userId, String ruleCode) {
        if (userId == null || ruleCode == null) {
            return false;
        }
        return experienceRecordMapper.countByUserRuleOnDate(userId, ruleCode, LocalDate.now()) > 0;
    }

    @Transactional
    public int grantSignInXp(Long userId, int streakDays, Long signInId) {
        int bonus = Math.min(Math.max(streakDays, 1), 7) * XP_SIGN_IN_STREAK;
        return grantXp(userId, ExperienceRuleCodes.SIGN_IN, XP_SIGN_IN_BASE + bonus,
                "SIGN_IN", signInId, "每日签到 +" + (XP_SIGN_IN_BASE + bonus) + " 经验");
    }

    @Transactional
    public void rewardPostApproved(Long userId, Long postId) {
        grantXp(userId, ExperienceRuleCodes.POST, XP_POST, "POST", postId, "发帖通过 +" + XP_POST + " 经验");
    }

    @Transactional
    public void rewardReplyCreate(Long userId, Long replyId) {
        if (hasXpRewardToday(userId, ExperienceRuleCodes.REPLY)) {
            return;
        }
        grantXp(userId, ExperienceRuleCodes.REPLY, XP_REPLY, "REPLY", replyId,
                "每日首次回复 +" + XP_REPLY + " 经验");
    }

    @Transactional
    public void rewardLike(Long userId, String refType, Long refId) {
        if (hasXpRewardToday(userId, ExperienceRuleCodes.LIKE)) {
            return;
        }
        grantXp(userId, ExperienceRuleCodes.LIKE, XP_LIKE, refType, refId,
                "每日首次点赞 +" + XP_LIKE + " 经验");
    }

    @Transactional
    protected int grantXp(Long userId, String ruleCode, int amount, String refType, Long refId, String remark) {
        if (userId == null || amount <= 0) {
            return 0;
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            return 0;
        }
        int current = user.getExperience() != null ? user.getExperience() : 0;
        int newExp = current + amount;
        int newLevel = LevelCalculator.levelFromExp(newExp);
        userMapper.updateExperienceAndLevel(userId, newExp, newLevel);

        ExperienceRecord record = new ExperienceRecord();
        record.setUserId(userId);
        record.setRuleCode(ruleCode);
        record.setAmount(amount);
        record.setBalanceAfter(newExp);
        record.setLevelAfter(newLevel);
        record.setRefType(refType);
        record.setRefId(refId);
        record.setRemark(remark);
        experienceRecordMapper.insert(record);
        return amount;
    }
}
