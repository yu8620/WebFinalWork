package org.example.webfinalwork.service.point;

import org.example.webfinalwork.common.PointRuleCodes;
import org.example.webfinalwork.dto.SignInDashboard;
import org.example.webfinalwork.dto.SignInFeedItem;
import org.example.webfinalwork.entity.SignIn;
import org.example.webfinalwork.mapper.SignInMapper;
import org.example.webfinalwork.service.ExperienceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class SignInService {

    @Autowired
    private SignInMapper signInMapper;

    @Autowired
    private PointLedgerService pointLedgerService;

    @Autowired
    private ExperienceService experienceService;

    public boolean hasSignedToday(Long userId) {
        return signInMapper.findByUserAndDate(userId, LocalDate.now()) != null;
    }

    public SignIn findLatestSignIn(Long userId) {
        return signInMapper.findLatestByUserId(userId);
    }

    public int countTotalSignIns(Long userId) {
        return signInMapper.countByUserId(userId);
    }

    public int currentStreak(Long userId) {
        SignIn today = signInMapper.findByUserAndDate(userId, LocalDate.now());
        if (today != null && today.getStreakDays() != null) {
            return today.getStreakDays();
        }
        SignIn latest = signInMapper.findLatestByUserId(userId);
        if (latest != null && latest.getSignDate() != null
                && latest.getSignDate().equals(LocalDate.now().minusDays(1))
                && latest.getStreakDays() != null) {
            return latest.getStreakDays();
        }
        return 0;
    }

    public SignInDashboard buildSignInDashboard(Long userId) {
        SignInDashboard dash = new SignInDashboard();
        dash.setBalance(pointLedgerService.getBalance(userId));
        dash.setSignedToday(hasSignedToday(userId));
        dash.setTotalDays(countTotalSignIns(userId));
        dash.setStreakDays(currentStreak(userId));
        dash.setLevelProgress(experienceService.buildLevelProgress(userId));
        dash.setLevel(dash.getLevelProgress().getLevel());
        dash.setPointsRank(pointLedgerService.userRank(userId));

        SignIn latest = findLatestSignIn(userId);
        if (dash.isSignedToday() && latest != null && latest.getPointsAwarded() != null) {
            dash.setRecentReward(latest.getPointsAwarded());
        } else if (latest != null && latest.getPointsAwarded() != null) {
            dash.setRecentReward(latest.getPointsAwarded());
        }

        LocalDate today = LocalDate.now();
        dash.setTodayCount(signInMapper.countByDate(today));
        dash.setYesterdayCount(signInMapper.countByDate(today.minusDays(1)));
        dash.setHistoricalHigh(signInMapper.maxDailyCount());
        return dash;
    }

    public List<SignInFeedItem> recentSignFeed(int limit) {
        return signInMapper.findRecentFeed(Math.min(Math.max(limit, 1), 50));
    }

    public List<SignInFeedItem> signInRank(int limit) {
        return signInMapper.findSignRank(Math.min(Math.max(limit, 1), 50));
    }

    @Transactional
    public SignIn signIn(Long userId) {
        LocalDate today = LocalDate.now();
        if (hasSignedToday(userId)) {
            throw new IllegalArgumentException("今日已签到，请明天再来");
        }
        if (!pointLedgerService.isRuleEnabled(PointRuleCodes.DAILY_SIGN)) {
            throw new IllegalStateException("签到功能暂未开放");
        }

        SignIn latest = signInMapper.findLatestByUserId(userId);
        int streak = 1;
        if (latest != null && latest.getSignDate() != null
                && latest.getSignDate().equals(today.minusDays(1))) {
            streak = (latest.getStreakDays() != null ? latest.getStreakDays() : 1) + 1;
        }

        int base = pointLedgerService.resolveRulePoints(PointRuleCodes.DAILY_SIGN, 5);
        int streakUnit = pointLedgerService.resolveRulePoints(PointRuleCodes.DAILY_SIGN_STREAK, 2);
        int streakBonus = Math.min(streak, 7) * streakUnit;
        int total = base + streakBonus;

        SignIn signIn = new SignIn();
        signIn.setUserId(userId);
        signIn.setSignDate(today);
        signIn.setPointsAwarded(total);
        signIn.setStreakDays(streak);
        signInMapper.insert(signIn);

        pointLedgerService.changePoints(userId, PointRuleCodes.DAILY_SIGN, total, "SIGN_IN", signIn.getId(),
                "每日签到，连续 " + streak + " 天");
        experienceService.grantSignInXp(userId, streak, signIn.getId());
        return signIn;
    }

    public int lastSignInXp(Long userId) {
        if (!hasSignedToday(userId)) {
            return 0;
        }
        SignIn latest = findLatestSignIn(userId);
        if (latest == null || latest.getSignDate() == null || !latest.getSignDate().equals(LocalDate.now())) {
            return 0;
        }
        int streak = latest.getStreakDays() != null ? latest.getStreakDays() : 1;
        return 10 + Math.min(Math.max(streak, 1), 7) * 3;
    }
}
