package org.example.webfinalwork.controller;

import jakarta.servlet.http.HttpSession;
import org.example.webfinalwork.config.RequireLogin;
import org.example.webfinalwork.entity.BrowseHistory;
import org.example.webfinalwork.entity.Favorite;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.BrowseHistoryMapper;
import org.example.webfinalwork.mapper.FavoriteMapper;
import org.example.webfinalwork.mapper.PostMapper;
import org.example.webfinalwork.config.UploadPathResolver;
import org.example.webfinalwork.mapper.UserMapper;
import org.example.webfinalwork.service.ExperienceService;
import org.example.webfinalwork.service.PointService;
import org.example.webfinalwork.service.UserService;
import org.example.webfinalwork.service.UserSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/profile")
@RequireLogin
public class UserProfileController {

    private static final long MAX_AVATAR_SIZE = 2 * 1024 * 1024;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BrowseHistoryMapper browseHistoryMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private UserSessionService userSessionService;

    @Autowired
    private UploadPathResolver uploadPathResolver;

    @Autowired
    private ExperienceService experienceService;

    @Autowired
    private PointService pointService;

    @GetMapping
    public String profile(@RequestParam(defaultValue = "posts") String tab,
                          HttpSession session, Model model) {
        User user = userSessionService.refreshAndValidate(session);
        if (user == null) {
            return "redirect:/login";
        }
        List<BrowseHistory> histories = browseHistoryMapper.findByUserId(user.getId());
        List<Post> myPosts = postMapper.findByUserId(user.getId());
        List<Favorite> favorites = favoriteMapper.findByUserId(user.getId());
        model.addAttribute("user", user);
        model.addAttribute("histories", histories);
        model.addAttribute("myPosts", myPosts);
        model.addAttribute("favorites", favorites);
        model.addAttribute("levelProgress", experienceService.buildLevelProgress(user.getId()));
        model.addAttribute("recentXpRecords", experienceService.recentRecords(user.getId(), 8));
        model.addAttribute("pointsBalance", pointService.getBalance(user.getId()));
        model.addAttribute("pointsRank", pointService.userRank(user.getId()));
        model.addAttribute("signedToday", pointService.hasSignedToday(user.getId()));
        String activeTab = switch (tab) {
            case "favorites", "history" -> tab;
            default -> "posts";
        };
        model.addAttribute("activeTab", activeTab);
        return "site/profile";
    }

    @PostMapping("/username")
    public String updateUsername(@RequestParam String username, HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        User user = userSessionService.getCurrentUser(session);
        String trimmed = username != null ? username.trim() : "";
        if (trimmed.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "用户名不能为空");
            return "redirect:/profile";
        }
        if (!userService.isUsernameAvailable(trimmed, user.getId())) {
            redirectAttributes.addFlashAttribute("error", "用户名已被占用");
            return "redirect:/profile";
        }
        user.setUsername(trimmed);
        userMapper.updateUsername(user);
        userSessionService.updateSessionUser(session, userMapper.findById(user.getId()));
        redirectAttributes.addFlashAttribute("success", "用户名已更新");
        return "redirect:/profile";
    }

    @PostMapping("/avatar")
    public String uploadAvatar(@RequestParam("file") MultipartFile file, HttpSession session,
                               RedirectAttributes redirectAttributes) throws Exception {
        User user = userSessionService.getCurrentUser(session);

        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "请选择图片文件");
            return "redirect:/profile";
        }
        if (file.getSize() > MAX_AVATAR_SIZE) {
            redirectAttributes.addFlashAttribute("error", "头像大小不能超过 2MB");
            return "redirect:/profile";
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            redirectAttributes.addFlashAttribute("error", "文件名无效");
            return "redirect:/profile";
        }

        String extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        if (!extension.matches("\\.(jpg|jpeg|png|gif|webp)")) {
            redirectAttributes.addFlashAttribute("error", "仅支持 jpg/png/gif/webp 格式");
            return "redirect:/profile";
        }

        String newFilename = UUID.randomUUID() + extension;
        String uploadDir = uploadPathResolver.getAvatarsDir();
        file.transferTo(new File(uploadDir + newFilename));

        String avatarPath = uploadPathResolver.toAvatarsUrl(newFilename);
        user.setAvatar(avatarPath);
        userMapper.updateAvatar(user);
        userSessionService.updateSessionUser(session, userMapper.findById(user.getId()));
        redirectAttributes.addFlashAttribute("success", "头像上传成功");
        return "redirect:/profile";
    }

    @PostMapping("/update")
    public String updateProfile(@RequestParam String username,
                                @RequestParam(required = false) String bio,
                                @RequestParam(required = false) String email,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String workNature,
                                @RequestParam(required = false) String workLocation,
                                @RequestParam(required = false) String contactInfo,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User user = userSessionService.getCurrentUser(session);
        String trimmed = username != null ? username.trim() : "";
        if (trimmed.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "用户名不能为空");
            return "redirect:/profile";
        }
        if (!userService.isUsernameAvailable(trimmed, user.getId())) {
            redirectAttributes.addFlashAttribute("error", "用户名已被占用");
            return "redirect:/profile";
        }

        user.setUsername(trimmed);
        userMapper.updateUsername(user);
        user.setBio(bio != null ? bio.trim() : "");
        userMapper.updateBio(user);
        user.setEmail(trimOrEmpty(email));
        user.setPhone(trimOrEmpty(phone));
        user.setWorkNature(trimOrEmpty(workNature));
        user.setWorkLocation(trimOrEmpty(workLocation));
        user.setContactInfo(trimOrEmpty(contactInfo));
        userMapper.updateProfileDetails(user);
        userSessionService.updateSessionUser(session, userMapper.findById(user.getId()));
        redirectAttributes.addFlashAttribute("success", "资料已保存");
        return "redirect:/profile";
    }

    private static String trimOrEmpty(String value) {
        return value != null ? value.trim() : "";
    }

    @PostMapping("/password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        User user = userSessionService.getCurrentUser(session);
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "两次输入的新密码不一致");
            return "redirect:/profile";
        }
        try {
            userService.changePassword(user.getId(), oldPassword, newPassword);
            redirectAttributes.addFlashAttribute("success", "密码修改成功");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }
}
