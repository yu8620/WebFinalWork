package org.example.webfinalwork.service;

import org.example.webfinalwork.common.PageResult;
import org.example.webfinalwork.entity.BanAppeal;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.BanAppealMapper;
import org.example.webfinalwork.mapper.UserMapper;
import org.example.webfinalwork.support.AppealFormSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BanAppealService {

    private static final int PAGE_SIZE = 10;

    @Autowired
    private BanAppealMapper banAppealMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private OperationLogService operationLogService;

    public BanAppeal findLatestByUser(Long userId) {
        return banAppealMapper.findLatestByUserId(userId);
    }

    public int countPending() {
        return banAppealMapper.countPending();
    }

    public PageResult<BanAppeal> findAdminPaged(int page, String keyword, Integer status) {
        int safePage = Math.max(page, 1);
        int offset = (safePage - 1) * PAGE_SIZE;
        int total = banAppealMapper.countAdmin(keyword, status);
        List<BanAppeal> items = banAppealMapper.findAdminPaged(keyword, status, offset, PAGE_SIZE);
        return PageResult.of(items, safePage, PAGE_SIZE, total);
    }

    @Transactional
    public BanAppeal submitAppeal(User user, String content, String imageUrlsRaw) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("请先登录");
        }
        if (user.getStatus() == null || user.getStatus() == 1) {
            throw new IllegalArgumentException("仅封禁账号可提交申诉");
        }
        if (banAppealMapper.countPendingByUserId(user.getId()) > 0) {
            throw new IllegalArgumentException("您已有待审核的申诉，请等待管理员处理");
        }

        String contentTrim = AppealFormSupport.requireContent(content);
        List<String> images = AppealFormSupport.parseImageUrls(imageUrlsRaw);

        BanAppeal appeal = new BanAppeal();
        appeal.setUserId(user.getId());
        appeal.setContent(contentTrim);
        appeal.setImageList(images);
        appeal.setStatus(BanAppeal.STATUS_PENDING);
        banAppealMapper.insert(appeal);

        notificationService.notifyAdminsNewAppeal(user, appeal.getId(), contentTrim);
        return appeal;
    }

    @Transactional
    public void approve(Long appealId, User admin, String adminNote, String clientIp) {
        BanAppeal appeal = requirePendingAppeal(appealId);
        User target = userMapper.findById(appeal.getUserId());
        if (target == null) {
            throw new IllegalArgumentException("申诉用户不存在");
        }

        int updated = banAppealMapper.review(appealId, BanAppeal.STATUS_APPROVED,
                admin.getId(), AppealFormSupport.trimNote(adminNote));
        if (updated == 0) {
            throw new IllegalArgumentException("申诉已处理或不存在");
        }

        if (target.getStatus() != null && target.getStatus() == 0) {
            target.setStatus(1);
            userMapper.updateStatus(target);
            notificationService.notifyAccountUnbanned(target, admin);
        }
        notificationService.notifyAppealApproved(target, admin, AppealFormSupport.trimNote(adminNote));
        notificationService.markAppealPendingHandled(appealId);

        if (admin != null) {
            operationLogService.log(admin.getId(), admin.getUsername(), "UPDATE", "ban_appeals",
                    appealId, "管理员通过封禁申诉并解封用户：" + target.getUsername(), clientIp);
        }
    }

    @Transactional
    public void reject(Long appealId, User admin, String adminNote, String clientIp) {
        BanAppeal appeal = requirePendingAppeal(appealId);
        User target = userMapper.findById(appeal.getUserId());
        if (target == null) {
            throw new IllegalArgumentException("申诉用户不存在");
        }
        String note = AppealFormSupport.requireRejectNote(adminNote);

        int updated = banAppealMapper.review(appealId, BanAppeal.STATUS_REJECTED, admin.getId(), note);
        if (updated == 0) {
            throw new IllegalArgumentException("申诉已处理或不存在");
        }

        notificationService.notifyAppealRejected(target, admin, note);
        notificationService.markAppealPendingHandled(appealId);

        if (admin != null) {
            operationLogService.log(admin.getId(), admin.getUsername(), "UPDATE", "ban_appeals",
                    appealId, "管理员驳回封禁申诉：" + target.getUsername(), clientIp);
        }
    }

    private BanAppeal requirePendingAppeal(Long appealId) {
        BanAppeal appeal = banAppealMapper.findById(appealId);
        if (appeal == null) {
            throw new IllegalArgumentException("申诉不存在");
        }
        if (appeal.getStatus() == null || appeal.getStatus() != BanAppeal.STATUS_PENDING) {
            throw new IllegalArgumentException("该申诉已处理");
        }
        return appeal;
    }
}
