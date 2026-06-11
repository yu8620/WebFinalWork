package org.example.webfinalwork.service;

import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserSessionService {

    public static final String SESSION_USER = "user";
    public static final String CSRF_TOKEN = "_csrf";
    public static final String BAN_MESSAGE = "你的账号已经被封禁，无法进行此操作";
    public static final String BAN_BANNER_MESSAGE =
            "您的账号因违反社区条例已被封禁，仅可浏览帖子，无法发帖、回复、点赞或收藏。";

    @Autowired
    private UserMapper userMapper;

    public void setLoginUser(HttpSession session, User user) {
        session.setAttribute(SESSION_USER, sanitize(user));
        session.setAttribute(CSRF_TOKEN, UUID.randomUUID().toString());
    }

    public User sanitize(User user) {
        if (user == null) {
            return null;
        }
        User safe = new User();
        safe.setId(user.getId());
        safe.setUsername(user.getUsername());
        safe.setEmail(user.getEmail());
        safe.setPhone(user.getPhone());
        safe.setWorkNature(user.getWorkNature());
        safe.setWorkLocation(user.getWorkLocation());
        safe.setContactInfo(user.getContactInfo());
        safe.setAvatar(user.getAvatar());
        safe.setAvatarFrame(user.getAvatarFrame());
        safe.setDisplayBadge(user.getDisplayBadge());
        safe.setNickname(user.getNickname());
        safe.setBio(user.getBio());
        safe.setPoints(user.getPoints());
        safe.setExperience(user.getExperience());
        safe.setUserLevel(user.getUserLevel());
        safe.setRole(user.getRole());
        safe.setStatus(user.getStatus());
        safe.setCreatedAt(user.getCreatedAt());
        safe.setLastLogin(user.getLastLogin());
        safe.setPassword(null);
        return safe;
    }

    public User getCurrentUser(HttpSession session) {
        if (session == null) {
            return null;
        }
        return (User) session.getAttribute(SESSION_USER);
    }

    public boolean isBanned(User user) {
        return user != null && user.getStatus() != null && user.getStatus() != 1;
    }

    public void requireWritable(User user) {
        if (isBanned(user)) {
            throw new IllegalArgumentException(BAN_MESSAGE);
        }
    }

    /**
     * 从数据库刷新用户信息；账号已删除则清除 Session，封禁用户保持登录（只读）。
     */
    public User refreshAndValidate(HttpSession session) {
        User sessionUser = getCurrentUser(session);
        if (sessionUser == null) {
            return null;
        }
        User dbUser = userMapper.findById(sessionUser.getId());
        if (dbUser == null) {
            session.invalidate();
            return null;
        }
        User sanitized = sanitize(dbUser);
        session.setAttribute(SESSION_USER, sanitized);
        return sanitized;
    }

    public void updateSessionUser(HttpSession session, User updated) {
        if (session == null || updated == null) {
            return;
        }
        session.setAttribute(SESSION_USER, sanitize(updated));
    }

    public String getCsrfToken(HttpSession session) {
        if (session == null) {
            return null;
        }
        return (String) session.getAttribute(CSRF_TOKEN);
    }

    public boolean validateCsrf(HttpSession session, String token) {
        String sessionToken = getCsrfToken(session);
        return sessionToken != null && sessionToken.equals(token);
    }
}
