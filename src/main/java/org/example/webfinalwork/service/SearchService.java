package org.example.webfinalwork.service;

import org.example.webfinalwork.common.PageResult;
import org.example.webfinalwork.common.SearchScope;
import org.example.webfinalwork.common.SearchSort;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.PostMapper;
import org.example.webfinalwork.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class SearchService {

    private static final int MAX_KEYWORD_LENGTH = 50;
    private static final int MAX_USER_RESULTS = 5;

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private UserMapper userMapper;

    @Value("${bbs.page-size:10}")
    private int pageSize;

    public String normalizeKeyword(String keyword) {
        if (keyword == null) {
            return "";
        }
        String trimmed = keyword.trim();
        if (trimmed.length() > MAX_KEYWORD_LENGTH) {
            trimmed = trimmed.substring(0, MAX_KEYWORD_LENGTH);
        }
        return escapeLike(trimmed);
    }

    /** 转义 LIKE 通配符，避免用户输入 % / _ 扩大匹配范围 */
    private String escapeLike(String value) {
        return value.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    public List<Post> findHomeRecommendedPosts() {
        return postMapper.findRecommendedPosts();
    }

    public PageResult<Post> searchPosts(String keyword, String scope, String sort, Long boardId, int page) {
        String kw = normalizeKeyword(keyword);
        if (kw.isEmpty()) {
            return PageResult.of(Collections.emptyList(), 1, pageSize, 0);
        }
        String safeScope = SearchScope.normalize(scope);
        String safeSort = SearchSort.normalize(sort);
        int safePage = Math.max(page, 1);
        int total = postMapper.countSearchPublic(kw, safeScope, boardId);
        int offset = (safePage - 1) * pageSize;
        List<Post> items = postMapper.searchPublicPaged(kw, safeScope, safeSort, boardId, offset, pageSize);
        return PageResult.of(items, safePage, pageSize, total);
    }

    public List<User> searchUsers(String keyword) {
        String kw = normalizeKeyword(keyword);
        if (kw.isEmpty()) {
            return Collections.emptyList();
        }
        return userMapper.searchPublic(kw, MAX_USER_RESULTS);
    }

    public List<Post> findBoardHotPosts(Long boardId, int limit) {
        if (boardId == null || limit <= 0) {
            return Collections.emptyList();
        }
        return postMapper.findRecommendedByBoard(boardId, limit);
    }

    public List<Post> findGlobalHotPosts(int limit) {
        if (limit <= 0) {
            return Collections.emptyList();
        }
        List<Post> all = postMapper.findRecommendedPosts();
        return all.size() <= limit ? all : all.subList(0, limit);
    }
}
