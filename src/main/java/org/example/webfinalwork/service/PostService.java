package org.example.webfinalwork.service;

import org.example.webfinalwork.common.PageResult;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.Reply;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.BrowseHistoryMapper;
import org.example.webfinalwork.mapper.LikeMapper;
import org.example.webfinalwork.mapper.PostMapper;
import org.example.webfinalwork.mapper.ReplyMapper;
import org.example.webfinalwork.mapper.FavoriteMapper;
import org.example.webfinalwork.service.post.PostAuditService;
import org.example.webfinalwork.service.post.PostBountyService;
import org.example.webfinalwork.service.post.PostQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** 帖子模块门面：查询/审核/悬赏委托子服务，写操作保留在本类 */
@Service
public class PostService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private ReplyMapper replyMapper;

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private LikeMapper likeMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private BrowseHistoryMapper browseHistoryMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private HtmlSanitizeService htmlSanitizeService;

    @Autowired
    private BoardBanService boardBanService;

    @Autowired
    private PointService pointService;

    @Autowired
    private UserSessionService userSessionService;

    @Autowired
    private PostQueryService queryService;

    @Autowired
    private PostAuditService auditService;

    @Autowired
    private PostBountyService bountyService;

    public List<Post> findByBoardId(Long boardId) {
        return queryService.findByBoardId(boardId);
    }

    public PageResult<Post> findByBoardIdPaged(Long boardId, String tag, int page) {
        return queryService.findByBoardIdPaged(boardId, tag, page);
    }

    public PageResult<Post> findAdminPaged(int page, String keyword, Long boardId, Integer auditStatus) {
        return queryService.findAdminPaged(page, keyword, boardId, auditStatus);
    }

    public PageResult<Post> findPendingAuditByBoardPaged(Long boardId, int page) {
        return auditService.findPendingAuditByBoardPaged(boardId, page);
    }

    public int countPendingAuditByBoard(Long boardId) {
        return auditService.countPendingAuditByBoard(boardId);
    }

    @Transactional
    public boolean approvePost(Long postId) {
        return auditService.approvePost(postId);
    }

    @Transactional
    public boolean rejectPost(Long postId) {
        return auditService.rejectPost(postId);
    }

    public boolean isApproved(Post post) {
        return auditService.isApproved(post);
    }

    public boolean isRejected(Post post) {
        return auditService.isRejected(post);
    }

    @Transactional
    public boolean updateAndResubmit(Post post, User editor) {
        return auditService.updateAndResubmit(post, editor);
    }

    public boolean canViewPost(Post post, User user) {
        return queryService.canViewPost(post, user);
    }

    public Post findById(Long id) {
        return queryService.findById(id);
    }

    public Post findByIdWithoutView(Long id) {
        return queryService.findByIdWithoutView(id);
    }

    @Transactional
    public boolean createPost(Post post, boolean autoApprove, User author) {
        userSessionService.requireWritable(author);
        boardBanService.requireBoardWritable(author, post.getBoardId());
        bountyService.normalizeRewardPoints(post, null);
        bountyService.reserveBountyOnCreate(post, author);
        post.setTitle(htmlSanitizeService.sanitizePlainText(post.getTitle()));
        post.setContent(htmlSanitizeService.sanitize(post.getContent()));
        post.setBountyClaimed(0);
        post.setAuditStatus(autoApprove ? 1 : 0);
        if (postMapper.insert(post) <= 0) {
            return false;
        }
        if (post.getRewardPoints() != null && post.getRewardPoints() > 0) {
            pointService.reserveBounty(author.getId(), post.getId(), post.getRewardPoints());
        }
        if (autoApprove && post.getUserId() != null) {
            pointService.rewardPostApproved(author.getId(), post.getId());
        }
        return true;
    }

    @Transactional
    public boolean updatePost(Post post, User editor) {
        Post existing = postMapper.findById(post.getId());
        if (existing == null) {
            return false;
        }
        boardBanService.requirePostWritable(editor, existing);
        bountyService.applyRewardDeltaOnEdit(post, existing, editor);
        post.setTitle(htmlSanitizeService.sanitizePlainText(post.getTitle()));
        post.setContent(htmlSanitizeService.sanitize(post.getContent()));
        return postMapper.updateContent(post) > 0;
    }

    public boolean hasHelpTag(Post post) {
        return bountyService.hasHelpTag(post);
    }

    public void normalizeRewardPoints(Post post, Post existing) {
        bountyService.normalizeRewardPoints(post, existing);
    }

    public boolean isBountyOpen(Post post) {
        return bountyService.isBountyOpen(post);
    }

    @Transactional
    public boolean deletePost(Long postId) {
        Post post = postMapper.findById(postId);
        if (post == null) {
            return false;
        }
        bountyService.refundBountyIfUnclaimed(post);
        cleanupPostRelations(postId);
        return postMapper.delete(postId) > 0;
    }

    public String normalizeTag(String tag) {
        return queryService.normalizeTag(tag);
    }

    public List<Reply> findReplies(Long postId) {
        return replyMapper.findByPostId(postId);
    }

    public boolean setTop(Long postId, Integer isTop) {
        return postMapper.updateTop(postId, isTop) > 0;
    }

    public boolean setEssence(Long postId, Integer isEssence) {
        return postMapper.updateEssence(postId, isEssence) > 0;
    }

    public void cleanupPostRelations(Long postId) {
        try {
            replyMapper.deleteByPostId(postId);
            likeMapper.deleteByPostId(postId);
            favoriteMapper.deleteByPostId(postId);
            notificationService.deleteByPostId(postId);
            browseHistoryMapper.deleteByPostId(postId);
        } catch (Exception ignored) {
        }
    }

    public void logOperation(Long userId, String username, String type, String table,
                             Long recordId, String description, String ip) {
        operationLogService.log(userId, username, type, table, recordId, description, ip);
    }
}
