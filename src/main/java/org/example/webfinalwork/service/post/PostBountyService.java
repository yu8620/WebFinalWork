package org.example.webfinalwork.service.post;

import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.UserMapper;
import org.example.webfinalwork.service.PointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PostBountyService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PointService pointService;

    public boolean hasHelpTag(Post post) {
        if (post == null || post.getTags() == null || post.getTags().isBlank()) {
            return false;
        }
        for (String tag : post.getTags().split(",")) {
            if ("求助".equals(tag.trim())) {
                return true;
            }
        }
        return false;
    }

    public void normalizeRewardPoints(Post post, Post existing) {
        if (!hasHelpTag(post)) {
            post.setRewardPoints(0);
            return;
        }
        if (existing != null && Integer.valueOf(1).equals(existing.getBountyClaimed())) {
            post.setRewardPoints(existing.getRewardPoints() != null ? existing.getRewardPoints() : 0);
            return;
        }
        int pts = post.getRewardPoints() != null ? post.getRewardPoints() : 0;
        post.setRewardPoints(Math.min(100, Math.max(0, pts)));
    }

    public boolean isBountyOpen(Post post) {
        return hasHelpTag(post)
                && post.getRewardPoints() != null && post.getRewardPoints() > 0
                && !Integer.valueOf(1).equals(post.getBountyClaimed());
    }

    public void reserveBountyOnCreate(Post post, User author) {
        int reward = post.getRewardPoints() != null ? post.getRewardPoints() : 0;
        if (reward <= 0) {
            return;
        }
        User fresh = userMapper.findById(author.getId());
        if (fresh == null || fresh.getPoints() == null || fresh.getPoints() < reward) {
            throw new IllegalArgumentException("您的积分不足，无法设置 " + reward + " 分悬赏");
        }
    }

    public void applyRewardDeltaOnEdit(Post post, Post existing, User editor) {
        int oldReward = existing.getRewardPoints() != null ? existing.getRewardPoints() : 0;
        normalizeRewardPoints(post, existing);
        if (Integer.valueOf(1).equals(existing.getBountyClaimed())) {
            return;
        }
        int newReward = post.getRewardPoints() != null ? post.getRewardPoints() : 0;
        int delta = newReward - oldReward;
        if (delta == 0) {
            return;
        }
        User fresh = userMapper.findById(editor.getId());
        if (delta > 0 && (fresh == null || fresh.getPoints() == null || fresh.getPoints() < delta)) {
            throw new IllegalArgumentException("积分不足，无法将悬赏调整为 " + newReward + " 分");
        }
        pointService.adjustBountyDelta(editor.getId(), post.getId(), delta);
    }

    public void refundBountyIfUnclaimed(Post post) {
        if (post == null || post.getUserId() == null || !hasHelpTag(post)) {
            return;
        }
        if (Integer.valueOf(1).equals(post.getBountyClaimed())) {
            return;
        }
        int reward = post.getRewardPoints() != null ? post.getRewardPoints() : 0;
        if (reward > 0) {
            pointService.refundBounty(post.getUserId(), post.getId(), reward);
        }
    }
}
