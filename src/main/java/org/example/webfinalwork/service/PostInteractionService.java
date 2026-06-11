package org.example.webfinalwork.service;

import org.example.webfinalwork.entity.Favorite;
import org.example.webfinalwork.entity.Like;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.FavoriteMapper;
import org.example.webfinalwork.mapper.LikeMapper;
import org.example.webfinalwork.mapper.PostMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class PostInteractionService {

    @Autowired
    private LikeMapper likeMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private PostService postService;

    @Autowired
    private UserSessionService userSessionService;

    @Autowired
    private BoardBanService boardBanService;

    @Autowired
    private ExperienceService experienceService;

    @Transactional
    public Map<String, Object> toggleLike(User user, Long postId) {
        userSessionService.requireWritable(user);
        Post post = requireApprovedPost(postId);
        boardBanService.requirePostWritable(user, post);
        Like exist = likeMapper.findByUserAndPost(user.getId(), postId);
        boolean liked;
        if (exist != null) {
            likeMapper.delete(user.getId(), postId);
            postMapper.decreaseLikeCount(postId);
            liked = false;
        } else {
            Like like = new Like();
            like.setUserId(user.getId());
            like.setPostId(postId);
            likeMapper.insert(like);
            postMapper.increaseLikeCount(postId);
            liked = true;
            experienceService.rewardLike(user.getId(), "POST", postId);
        }
        return buildState(liked, postMapper.findById(postId).getLikeCount());
    }

    @Transactional
    public Map<String, Object> toggleFavorite(User user, Long postId) {
        userSessionService.requireWritable(user);
        Post post = requireApprovedPost(postId);
        boardBanService.requirePostWritable(user, post);
        Favorite exist = favoriteMapper.findByUserAndPost(user.getId(), postId);
        boolean favorited;
        if (exist != null) {
            favoriteMapper.delete(user.getId(), postId);
            postMapper.decreaseFavoriteCount(postId);
            favorited = false;
        } else {
            Favorite favorite = new Favorite();
            favorite.setUserId(user.getId());
            favorite.setPostId(postId);
            favoriteMapper.insert(favorite);
            postMapper.increaseFavoriteCount(postId);
            favorited = true;
        }
        Map<String, Object> state = new HashMap<>();
        state.put("favorited", favorited);
        state.put("count", post.getFavoriteCount());
        return state;
    }

    private Post requireApprovedPost(Long postId) {
        Post post = postMapper.findById(postId);
        if (post == null) {
            throw new IllegalArgumentException("帖子不存在");
        }
        if (!postService.isApproved(post)) {
            throw new IllegalArgumentException("帖子审核通过后才可点赞或收藏");
        }
        return post;
    }

    private Map<String, Object> buildState(boolean liked, int count) {
        Map<String, Object> state = new HashMap<>();
        state.put("liked", liked);
        state.put("count", count);
        return state;
    }
}
