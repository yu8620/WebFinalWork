package org.example.webfinalwork.support;

import org.example.webfinalwork.dto.BoardBanViewState;
import org.example.webfinalwork.entity.BrowseHistory;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.BrowseHistoryMapper;
import org.example.webfinalwork.mapper.FavoriteMapper;
import org.example.webfinalwork.mapper.LikeMapper;
import org.example.webfinalwork.service.BoardService;
import org.example.webfinalwork.service.PostService;
import org.example.webfinalwork.service.ReplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

import java.util.Collections;

@Component
public class PostDetailViewHelper {

    @Autowired
    private PostService postService;

    @Autowired
    private BoardService boardService;

    @Autowired
    private ReplyService replyService;

    @Autowired
    private LikeMapper likeMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private BrowseHistoryMapper browseHistoryMapper;

    public void populate(Model model, Post post, User user, Long postId, boolean auditFrom) {
        model.addAttribute("post", post);
        model.addAttribute("auditFrom", auditFrom);
        model.addAttribute("showAuditBar", user != null && post.getAuditStatus() != null && post.getAuditStatus() == 0
                && boardService.canAuditPost(user, post));
        model.addAttribute("showResubmitBar", user != null && post.getUserId().equals(user.getId())
                && postService.isRejected(post));

        boolean replyEnabled = postService.isApproved(post);
        boolean helpPost = postService.hasHelpTag(post);
        boolean canAdoptReply = user != null && user.getId().equals(post.getUserId())
                && replyEnabled && postService.isBountyOpen(post);
        model.addAttribute("replyEnabled", replyEnabled);
        model.addAttribute("helpPost", helpPost);
        model.addAttribute("canAdoptReply", canAdoptReply);

        boolean canModeratePost = user != null && replyEnabled
                && boardService.canModerateBoard(user, post.getBoardId());
        model.addAttribute("canModeratePost", canModeratePost);
        if (canModeratePost) {
            model.addAttribute("moderationRole", boardService.getModerationRoleLabel(user, post.getBoardId()));
        }

        if (replyEnabled) {
            model.addAttribute("flatReplies", replyService.flattenReplyTree(postId, user));
            model.addAttribute("replyCount", replyService.countReplies(postId));
        } else {
            model.addAttribute("flatReplies", Collections.emptyList());
            model.addAttribute("replyCount", 0);
        }

        if (user != null) {
            recordBrowseHistory(user, post);
            if (replyEnabled) {
                model.addAttribute("liked", likeMapper.findByUserAndPost(user.getId(), postId) != null);
                model.addAttribute("favorited", favoriteMapper.findByUserAndPost(user.getId(), postId) != null);
            } else {
                model.addAttribute("liked", false);
                model.addAttribute("favorited", false);
            }
        } else {
            model.addAttribute("liked", false);
            model.addAttribute("favorited", false);
        }
    }

    public void applyBoardBanState(Model model, BoardBanViewState state) {
        BoardBanViewHelper.apply(model, state);
    }

    private void recordBrowseHistory(User user, Post post) {
        try {
            BrowseHistory history = new BrowseHistory();
            history.setUserId(user.getId());
            history.setPostId(post.getId());
            history.setPostTitle(post.getTitle());
            browseHistoryMapper.insertOrUpdate(history);
        } catch (Exception ignored) {
        }
    }
}
