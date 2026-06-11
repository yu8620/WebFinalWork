package org.example.webfinalwork.service;

import org.example.webfinalwork.entity.Board;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.Reply;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.entity.ReplyLike;
import org.example.webfinalwork.mapper.NotificationMapper;
import org.example.webfinalwork.mapper.PostMapper;
import org.example.webfinalwork.mapper.ReplyLikeMapper;
import org.example.webfinalwork.mapper.ReplyMapper;
import org.example.webfinalwork.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ReplyService {

    @Autowired
    private ReplyMapper replyMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private NotificationContentService notificationContentService;

    @Autowired
    private PointService pointService;

    @Autowired
    private PostService postService;

    @Autowired
    private NotificationMapper notificationMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ReplyLikeMapper replyLikeMapper;

    @Autowired
    private BoardService boardService;

    @Autowired
    private UserSessionService userSessionService;

    @Autowired
    private BoardBanService boardBanService;

    @Autowired
    private ExperienceService experienceService;

    /**
     * 查询回复并构建楼中楼树形结构
     */
    public List<Reply> findReplyTree(Long postId) {
        return findReplyTree(postId, null);
    }

    public List<Reply> findReplyTree(Long postId, User viewer) {
        List<Reply> all = replyMapper.findByPostId(postId);
        Map<Long, Reply> map = new HashMap<>();
        List<Reply> roots = new ArrayList<>();

        for (Reply r : all) {
            r.setChildren(new ArrayList<>());
            r.setFormattedContent(notificationContentService.formatReplyContent(r.getContent()));
            map.put(r.getId(), r);
        }

        for (Reply r : all) {
            if (r.getParentId() == null) {
                roots.add(r);
            } else {
                Reply parent = map.get(r.getParentId());
                if (parent != null) {
                    parent.getChildren().add(r);
                } else {
                    roots.add(r);
                }
            }
        }
        Post post = postMapper.findById(postId);
        applyRoleFlags(roots, post);
        if (viewer != null) {
            applyLikedFlags(roots, new HashSet<>(replyLikeMapper.findReplyIdsByUserAndPost(viewer.getId(), postId)));
        }
        return roots;
    }

    private void applyRoleFlags(List<Reply> nodes, Post post) {
        Long postAuthorId = post != null ? post.getUserId() : null;
        Long boardOwnerId = resolveBoardOwnerId(post);
        for (Reply node : nodes) {
            node.setPostAuthor(postAuthorId != null && postAuthorId.equals(node.getUserId()));
            node.setAuthorIsBoardOwner(boardOwnerId != null && boardOwnerId.equals(node.getUserId()));
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                applyRoleFlags(node.getChildren(), post);
            }
        }
    }

    private Long resolveBoardOwnerId(Post post) {
        if (post == null || post.getBoardId() == null) {
            return null;
        }
        Board board = boardService.findById(post.getBoardId());
        return board != null ? board.getOwnerId() : null;
    }

    private void applyReplyRoleFlags(Reply reply, Post post) {
        if (reply == null) {
            return;
        }
        Long boardOwnerId = resolveBoardOwnerId(post);
        reply.setPostAuthor(post != null && post.getUserId() != null
                && post.getUserId().equals(reply.getUserId()));
        reply.setAuthorIsBoardOwner(boardOwnerId != null && boardOwnerId.equals(reply.getUserId()));
    }

    private void applyLikedFlags(List<Reply> nodes, Set<Long> likedReplyIds) {
        for (Reply node : nodes) {
            node.setLiked(likedReplyIds.contains(node.getId()));
            if (node.getLikeCount() == null) {
                node.setLikeCount(0);
            }
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                applyLikedFlags(node.getChildren(), likedReplyIds);
            }
        }
    }

    /**
     * 将回复树展平为列表（带 depth 字段），供 Thymeleaf 简单循环渲染
     */
    public List<Reply> flattenReplyTree(Long postId) {
        return flattenReplyTree(postId, null);
    }

    public List<Reply> flattenReplyTree(Long postId, User viewer) {
        List<Reply> flat = new ArrayList<>();
        appendFlattened(findReplyTree(postId, viewer), flat, 0);
        return flat;
    }

    private void appendFlattened(List<Reply> nodes, List<Reply> flat, int depth) {
        for (Reply node : nodes) {
            node.setDepth(depth);
            node.setIndentStyle(depth > 0 ? "margin-left: " + (depth * 28) + "px" : "");
            node.setNestedClass(depth > 0 ? "reply-child" : "");
            flat.add(node);
            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                appendFlattened(node.getChildren(), flat, depth + 1);
            }
        }
    }

    /**
     * 统计回复总数（含楼中楼）
     */
    public int countReplies(Long postId) {
        return replyMapper.findByPostId(postId).size();
    }

    @Transactional
    public Reply addReply(User user, Long postId, String content, Long parentId, String ip) {
        userSessionService.requireWritable(user);
        Post post = postMapper.findById(postId);
        if (post == null) {
            throw new IllegalArgumentException("帖子不存在");
        }
        if (!postService.isApproved(post)) {
            throw new IllegalArgumentException("帖子审核通过后才可回复");
        }
        boardBanService.requirePostWritable(user, post);

        Reply parentReply = null;
        if (parentId != null) {
            parentReply = replyMapper.findById(parentId);
            if (parentReply == null || !parentReply.getPostId().equals(postId)) {
                throw new IllegalArgumentException("引用的回复不存在");
            }
            if (notificationService.containsImage(content)) {
                throw new IllegalArgumentException("楼中楼回复仅支持文字和表情，不支持上传图片");
            }
        } else {
            notificationService.validateReplyImages(content);
        }

        Reply reply = new Reply();
        reply.setPostId(postId);
        reply.setUserId(user.getId());
        reply.setParentId(parentId);
        reply.setContent(content);
        replyMapper.insert(reply);

        notificationService.notifyAfterReply(user, post, reply, parentReply, content);
        pointService.rewardReplyCreate(user.getId(), reply.getId());

        postService.logOperation(user.getId(), user.getUsername(), "INSERT", "replies",
                reply.getId(), "用户回复了帖子 #" + postId, ip);

        Reply saved = replyMapper.findById(reply.getId());
        saved.setFormattedContent(notificationContentService.formatReplyContent(saved.getContent()));
        saved.setChildren(new ArrayList<>());
        applyReplyRoleFlags(saved, post);
        return saved;
    }

    @Transactional
    public Reply updateReply(User user, Long postId, Long replyId, String content, String ip) {
        userSessionService.requireWritable(user);
        Post post = postMapper.findById(postId);
        if (post == null) {
            throw new IllegalArgumentException("帖子不存在");
        }
        if (!postService.isApproved(post)) {
            throw new IllegalArgumentException("帖子未通过审核，无法编辑回复");
        }
        Reply reply = replyMapper.findById(replyId);
        if (reply == null || !reply.getPostId().equals(postId)) {
            throw new IllegalArgumentException("回复不存在");
        }
        boolean isModerator = boardService.canModerateBoard(user, post.getBoardId());
        if (!reply.getUserId().equals(user.getId()) && !isModerator) {
            throw new IllegalArgumentException("您没有权限编辑此回复");
        }
        if (!isModerator) {
            boardBanService.requirePostWritable(user, post);
        }
        validateReplyContent(reply.getParentId(), content);

        replyMapper.updateContent(replyId, content);

        postService.logOperation(user.getId(), user.getUsername(), "UPDATE", "replies",
                replyId, "用户编辑了回复 #" + replyId, ip);

        Reply saved = replyMapper.findById(replyId);
        saved.setFormattedContent(notificationContentService.formatReplyContent(saved.getContent()));
        saved.setChildren(new ArrayList<>());
        applyReplyRoleFlags(saved, post);
        return saved;
    }

    @Transactional
    public void deleteReply(User user, Long postId, Long replyId, String ip) {
        userSessionService.requireWritable(user);
        Post post = postMapper.findById(postId);
        Reply reply = replyMapper.findById(replyId);
        if (reply == null || !reply.getPostId().equals(postId)) {
            throw new IllegalArgumentException("回复不存在");
        }
        boolean isModerator = post != null && boardService.canModerateBoard(user, post.getBoardId());
        if (!reply.getUserId().equals(user.getId()) && !isModerator) {
            throw new IllegalArgumentException("您没有权限删除此回复");
        }
        if (!isModerator && post != null) {
            boardBanService.requirePostWritable(user, post);
        }
        deleteReplyCascade(replyId);
        postService.logOperation(user.getId(), user.getUsername(), "DELETE", "replies",
                replyId, "用户删除了回复 #" + replyId, ip);
    }

    private void deleteReplyCascade(Long replyId) {
        for (Long childId : replyMapper.findChildIds(replyId)) {
            deleteReplyCascade(childId);
        }
        notificationMapper.deleteByReplyId(replyId);
        replyMapper.deleteById(replyId);
    }

    @Transactional
    public Map<String, Object> toggleReplyLike(User user, Long postId, Long replyId) {
        userSessionService.requireWritable(user);
        Post post = postMapper.findById(postId);
        if (post == null) {
            throw new IllegalArgumentException("帖子不存在");
        }
        if (!postService.isApproved(post)) {
            throw new IllegalArgumentException("帖子审核通过后才可点赞回复");
        }
        boardBanService.requirePostWritable(user, post);
        Reply reply = replyMapper.findById(replyId);
        if (reply == null || !reply.getPostId().equals(postId)) {
            throw new IllegalArgumentException("回复不存在");
        }
        ReplyLike exist = replyLikeMapper.findByUserAndReply(user.getId(), replyId);
        boolean liked;
        if (exist != null) {
            replyLikeMapper.delete(user.getId(), replyId);
            replyMapper.decreaseLikeCount(replyId);
            liked = false;
        } else {
            ReplyLike like = new ReplyLike();
            like.setUserId(user.getId());
            like.setReplyId(replyId);
            replyLikeMapper.insert(like);
            replyMapper.increaseLikeCount(replyId);
            liked = true;
            experienceService.rewardLike(user.getId(), "REPLY", replyId);
        }
        Reply updated = replyMapper.findById(replyId);
        Map<String, Object> state = new HashMap<>();
        state.put("liked", liked);
        state.put("count", updated.getLikeCount() != null ? updated.getLikeCount() : 0);
        state.put("replyId", replyId);
        return state;
    }

    @Transactional
    public Reply adoptReply(User op, Long postId, Long replyId, String ip) {
        userSessionService.requireWritable(op);
        Post post = postMapper.findById(postId);
        if (post == null) {
            throw new IllegalArgumentException("帖子不存在");
        }
        if (!post.getUserId().equals(op.getId())) {
            throw new IllegalArgumentException("仅楼主可采纳回复并发放悬赏");
        }
        if (!postService.isApproved(post)) {
            throw new IllegalArgumentException("帖子审核通过后才可采纳回复");
        }
        if (!postService.isBountyOpen(post)) {
            throw new IllegalArgumentException("该帖暂无可用悬赏或悬赏已发放");
        }
        boardBanService.requirePostWritable(op, post);
        Reply reply = replyMapper.findById(replyId);
        if (reply == null || !reply.getPostId().equals(postId)) {
            throw new IllegalArgumentException("回复不存在");
        }
        if (reply.getUserId().equals(op.getId())) {
            throw new IllegalArgumentException("不能采纳自己的回复");
        }
        if (Integer.valueOf(1).equals(reply.getIsAdopted())) {
            throw new IllegalArgumentException("该回复已被采纳");
        }
        int points = post.getRewardPoints();
        pointService.rewardBounty(reply.getUserId(), replyId, points);
        replyMapper.markAdopted(replyId, points);
        postMapper.markBountyClaimed(postId);
        notificationService.notifyReplyAdopted(post, reply, op, points);
        postService.logOperation(op.getId(), op.getUsername(), "UPDATE", "replies",
                replyId, "楼主采纳回复并奖励 " + points + " 积分（帖子 #" + postId + "）", ip);
        Reply saved = replyMapper.findById(replyId);
        saved.setFormattedContent(notificationContentService.formatReplyContent(saved.getContent()));
        saved.setChildren(new ArrayList<>());
        return saved;
    }

    private void validateReplyContent(Long parentId, String content) {
        if (parentId != null) {
            if (notificationService.containsImage(content)) {
                throw new IllegalArgumentException("楼中楼回复仅支持文字和表情，不支持上传图片");
            }
        } else {
            notificationService.validateReplyImages(content);
        }
    }
}
