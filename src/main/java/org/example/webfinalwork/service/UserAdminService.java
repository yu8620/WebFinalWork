package org.example.webfinalwork.service;

import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 管理员对用户账号的治理操作 */
@Service
public class UserAdminService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private PointService pointService;

    @Transactional
    public void toggleBan(User admin, Long targetUserId, String clientIp) {
        User target = userMapper.findById(targetUserId);
        if (target == null || "ADMIN".equals(target.getRole())) {
            throw new IllegalArgumentException("无法操作该用户");
        }
        int newStatus = target.getStatus() == 1 ? 0 : 1;
        target.setStatus(newStatus);
        userMapper.updateStatus(target);
        if (newStatus == 0) {
            notificationService.notifyAccountBanned(target, admin);
        } else {
            notificationService.notifyAccountUnbanned(target, admin);
        }
        if (admin != null) {
            String action = newStatus == 1 ? "解封" : "封禁";
            operationLogService.log(admin.getId(), admin.getUsername(), "UPDATE", "users",
                    targetUserId, "管理员" + action + "用户：" + target.getUsername(), clientIp);
        }
    }

    public void updatePoints(User admin, Long targetUserId, Integer points, String clientIp) {
        User target = userMapper.findById(targetUserId);
        if (target == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if ("ADMIN".equals(target.getRole())) {
            throw new IllegalArgumentException("不能修改管理员账号积分");
        }
        if (points == null || points < 0 || points > 99999) {
            throw new IllegalArgumentException("积分须在 0～99999 之间");
        }
        pointService.setPointsByAdmin(targetUserId, points, "管理员修改积分为：" + points);
        if (admin != null) {
            operationLogService.log(admin.getId(), admin.getUsername(), "UPDATE", "users",
                    targetUserId, "管理员修改用户积分为：" + points, clientIp);
        }
    }
}
