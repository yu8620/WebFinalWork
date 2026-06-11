package org.example.webfinalwork.service.post;

import org.example.webfinalwork.common.PageResult;
import org.example.webfinalwork.common.PostTags;
import org.example.webfinalwork.entity.Post;
import org.example.webfinalwork.entity.User;
import org.example.webfinalwork.mapper.PostMapper;
import org.example.webfinalwork.service.BoardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostQueryService {

    @Autowired
    private PostMapper postMapper;

    @Autowired
    private BoardService boardService;

    @Value("${bbs.page-size:10}")
    private int defaultPageSize;

    public List<Post> findByBoardId(Long boardId) {
        return postMapper.findByBoardId(boardId);
    }

    public PageResult<Post> findByBoardIdPaged(Long boardId, String tag, int page) {
        int pageSize = defaultPageSize;
        int safePage = Math.max(page, 1);
        String safeTag = normalizeTag(tag);
        int total = postMapper.countByBoardIdAndTag(boardId, safeTag);
        int offset = (safePage - 1) * pageSize;
        List<Post> items = postMapper.findByBoardIdPaged(boardId, safeTag, offset, pageSize);
        return PageResult.of(items, safePage, pageSize, total);
    }

    public PageResult<Post> findAdminPaged(int page, String keyword, Long boardId, Integer auditStatus) {
        int pageSize = defaultPageSize;
        int safePage = Math.max(page, 1);
        String kw = normalizeKeyword(keyword);
        int total = postMapper.countAdmin(kw, boardId, auditStatus);
        int offset = (safePage - 1) * pageSize;
        List<Post> items = postMapper.findAdminPaged(kw, boardId, auditStatus, offset, pageSize);
        return PageResult.of(items, safePage, pageSize, total);
    }

    public Post findById(Long id) {
        postMapper.increaseViewCount(id);
        return postMapper.findById(id);
    }

    public Post findByIdWithoutView(Long id) {
        return postMapper.findById(id);
    }

    public boolean canViewPost(Post post, User user) {
        if (post == null) {
            return false;
        }
        if (post.getAuditStatus() == null || post.getAuditStatus() == 1) {
            return true;
        }
        if (user == null) {
            return false;
        }
        return post.getUserId().equals(user.getId())
                || boardService.canModerateBoard(user, post.getBoardId());
    }

    public String normalizeTag(String tag) {
        if (tag == null || tag.isBlank()) {
            return null;
        }
        return PostTags.normalize(tag.trim());
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return keyword.trim();
    }
}
