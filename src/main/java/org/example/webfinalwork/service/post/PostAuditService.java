package org.example.webfinalwork.service.post;

import org.example.webfinalwork.common.PageResult;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.FavoriteMapper;
import org.example.webfinalwork.mapper.LikeMapper;
import org.example.webfinalwork.mapper.PostMapper;
import org.example.webfinalwork.mapper.ReplyMapper;
import org.example.webfinalwork.service.HtmlSanitizeService;
import org.example.webfinalwork.service.NotificationService;
import org.example.webfinalwork.service.PointService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PostAuditService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private ReplyMapper replyMapper;

    @Autowired
    private LikeMapper likeMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private PointService pointService;

    @Autowired
    private PostBountyService bountyService;

    @Autowired
    private HtmlSanitizeService htmlSanitizeService;

    @Value("${bbs.page-size:10}")
    private int defaultPageSize;

    public PageResult<Post> findPendingAuditByBoardPaged(Long boardId, int page) {
        int pageSize = defaultPageSize;
        int safePage = Math.max(page, 1);
        int total = postMapper.countPendingAuditByBoard(boardId);
        int offset = (safePage - 1) * pageSize;
        List<Post> items = postMapper.findPendingAuditByBoardPaged(boardId, offset, pageSize);
        return PageResult.of(items, safePage, pageSize, total);
    }

    public int countPendingAuditByBoard(Long boardId) {
        if (boardId == null) {
            return 0;
        }
        return postMapper.countPendingAuditByBoard(boardId);
    }

    @Transactional
    public boolean approvePost(Long postId) {
        Post post = postMapper.findById(postId);
        if (post == null) {
            return false;
        }
        boolean wasPending = post.getAuditStatus() != null && post.getAuditStatus() == 0;
        boolean ok = postMapper.updateAuditStatus(postId, 1) > 0;
        if (ok && wasPending && post.getUserId() != null) {
            pointService.rewardPostApproved(post.getUserId(), postId);
        }
        return ok;
    }

    @Transactional
    public boolean rejectPost(Long postId) {
        Post post = postMapper.findById(postId);
        replyMapper.deleteByPostId(postId);
        likeMapper.deleteByPostId(postId);
        favoriteMapper.deleteByPostId(postId);
        postMapper.resetInteractionCounts(postId);
        notificationService.deleteByPostId(postId);
        bountyService.refundBountyIfUnclaimed(post);
        return postMapper.updateAuditStatus(postId, 2) > 0;
    }

    public boolean isApproved(Post post) {
        return post != null && (post.getAuditStatus() == null || post.getAuditStatus() == 1);
    }

    public boolean isRejected(Post post) {
        return post != null && post.getAuditStatus() != null && post.getAuditStatus() == 2;
    }

    @Transactional
    public boolean updateAndResubmit(Post post, User editor) {
        Post existing = postMapper.findById(post.getId());
        if (existing == null) {
            return false;
        }
        bountyService.applyRewardDeltaOnEdit(post, existing, editor);
        post.setTitle(htmlSanitizeService.sanitizePlainText(post.getTitle()));
        post.setContent(htmlSanitizeService.sanitize(post.getContent()));
        if (postMapper.updateContent(post) <= 0) {
            return false;
        }
        return postMapper.updateAuditStatus(post.getId(), 0) > 0;
    }
}
