package org.example.webfinalwork.service;

import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private PointService pointService;
    
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            userMapper.updateLastLogin(user.getId());
            return user;
        }
        return null;
    }
    
    /**
     * @return 成功返回 null，失败返回错误提示
     */
    public String register(User user) {
        if (user == null) {
            return "请填写注册信息";
        }
        String username = user.getUsername() != null ? user.getUsername().trim() : "";
        String password = user.getPassword() != null ? user.getPassword().trim() : "";
        if (username.isEmpty()) {
            return "用户名不能为空";
        }
        if (password.length() < 3) {
            return "密码至少 3 个字符";
        }
        if (userMapper.findByUsername(username) != null) {
            return "用户名已存在";
        }
        user.setUsername(username);
        user.setPassword(password);
        user.setRole("USER");
        user.setPoints(0);
        user.setStatus(1);
        if (userMapper.insert(user) <= 0) {
            return "注册失败，请稍后重试";
        }
        pointService.grantRegister(user.getId());
        return null;
    }
    
    public User findById(Long id) {
        return userMapper.findById(id);
    }

    public boolean isUsernameAvailable(String username, Long excludeId) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        return userMapper.countByUsernameExcludeId(username.trim(), excludeId) == 0;
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (oldPassword == null || !user.getPassword().equals(oldPassword)) {
            throw new IllegalArgumentException("原密码不正确");
        }
        String trimmedNew = newPassword != null ? newPassword.trim() : "";
        if (trimmedNew.length() < 3) {
            throw new IllegalArgumentException("新密码至少 3 个字符");
        }
        if (trimmedNew.equals(oldPassword)) {
            throw new IllegalArgumentException("新密码不能与原密码相同");
        }
        userMapper.updatePassword(userId, trimmedNew);
    }
    
    /**
     * 记录操作日志
     */
    public void logOperation(Long userId, String username, String type, String table,
                             Long recordId, String description, String ip) {
        operationLogService.log(userId, username, type, table, recordId, description, ip);
    }
}