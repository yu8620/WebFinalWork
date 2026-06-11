package org.example.webfinalwork.mapper;



import org.apache.ibatis.annotations.*;

import org.example.webfinalwork.entity.Post;



import java.util.List;

import java.util.Map;



@Mapper

public interface PostMapper {



    String POST_SELECT = "SELECT p.*, u.username, u.avatar, u.display_badge, b.name as board_name, " +

            "(SELECT COUNT(*) FROM replies r WHERE r.post_id = p.id) as replyCount, " +

            "(CASE WHEN b.owner_id IS NOT NULL AND b.owner_id = p.user_id THEN 1 ELSE 0 END) as author_is_board_owner " +

            "FROM posts p " +

            "LEFT JOIN users u ON p.user_id = u.id " +

            "LEFT JOIN boards b ON p.board_id = b.id ";



    @Select(POST_SELECT +

            "WHERE p.board_id = #{boardId} AND p.audit_status = 1 " +

            "ORDER BY p.is_top DESC, p.created_at DESC")

    List<Post> findByBoardId(Long boardId);



    @Select("SELECT COUNT(*) FROM posts WHERE board_id = #{boardId} AND audit_status = 1 " +

            "AND (#{tag} IS NULL OR #{tag} = '' OR FIND_IN_SET(#{tag}, tags))")

    int countByBoardIdAndTag(@Param("boardId") Long boardId, @Param("tag") String tag);



    @Select(POST_SELECT +

            "WHERE p.board_id = #{boardId} AND p.audit_status = 1 " +

            "AND (#{tag} IS NULL OR #{tag} = '' OR FIND_IN_SET(#{tag}, tags)) " +

            "ORDER BY p.is_top DESC, p.created_at DESC " +

            "LIMIT #{limit} OFFSET #{offset}")

    List<Post> findByBoardIdPaged(@Param("boardId") Long boardId,

                                  @Param("tag") String tag,

                                  @Param("offset") int offset,

                                  @Param("limit") int limit);



    @Select("<script>" + POST_SELECT + " WHERE 1=1 " +

            "<if test='keyword != null and keyword != \"\"'>" +

            " AND (p.title LIKE CONCAT('%',#{keyword},'%') OR u.username LIKE CONCAT('%',#{keyword},'%'))" +

            "</if>" +

            "<if test='boardId != null'> AND p.board_id = #{boardId}</if>" +

            "<if test='auditStatus != null'> AND p.audit_status = #{auditStatus}</if>" +

            " ORDER BY p.created_at DESC LIMIT #{limit} OFFSET #{offset}" +

            "</script>")

    List<Post> findAdminPaged(@Param("keyword") String keyword,

                              @Param("boardId") Long boardId,

                              @Param("auditStatus") Integer auditStatus,

                              @Param("offset") int offset,

                              @Param("limit") int limit);



    @Select("<script>SELECT COUNT(*) FROM posts p " +

            "LEFT JOIN users u ON p.user_id = u.id WHERE 1=1 " +

            "<if test='keyword != null and keyword != \"\"'>" +

            " AND (p.title LIKE CONCAT('%',#{keyword},'%') OR u.username LIKE CONCAT('%',#{keyword},'%'))" +

            "</if>" +

            "<if test='boardId != null'> AND p.board_id = #{boardId}</if>" +

            "<if test='auditStatus != null'> AND p.audit_status = #{auditStatus}</if>" +

            "</script>")

    int countAdmin(@Param("keyword") String keyword,

                   @Param("boardId") Long boardId,

                   @Param("auditStatus") Integer auditStatus);



    @Select(POST_SELECT + "WHERE p.audit_status = 0 AND p.board_id = #{boardId} ORDER BY p.created_at ASC " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<Post> findPendingAuditByBoardPaged(@Param("boardId") Long boardId,
                                            @Param("offset") int offset,
                                            @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM posts WHERE audit_status = 0 AND board_id = #{boardId}")
    int countPendingAuditByBoard(Long boardId);



    @Update("UPDATE posts SET like_count = like_count + 1 WHERE id = #{postId}")

    int increaseLikeCount(Long postId);



    @Update("UPDATE posts SET like_count = GREATEST(like_count - 1, 0) WHERE id = #{postId}")

    int decreaseLikeCount(Long postId);



    @Update("UPDATE posts SET favorite_count = favorite_count + 1 WHERE id = #{postId}")

    int increaseFavoriteCount(Long postId);



    @Update("UPDATE posts SET favorite_count = GREATEST(favorite_count - 1, 0) WHERE id = #{postId}")

    int decreaseFavoriteCount(Long postId);



    @Update("UPDATE posts SET like_count = 0, favorite_count = 0 WHERE id = #{postId}")

    int resetInteractionCounts(Long postId);



    @Select(POST_SELECT + "WHERE p.id = #{id}")

    Post findById(Long id);



    @Select(POST_SELECT + "ORDER BY p.created_at DESC")

    List<Post> findAllWithUserAndBoard();



    @Select(POST_SELECT +

            "WHERE p.audit_status = 1 " +

            "ORDER BY (replyCount * 2 + IFNULL(p.like_count, 0) + IFNULL(p.favorite_count, 0)) DESC, " +

            "p.view_count DESC, p.created_at DESC LIMIT 10")

    List<Post> findRecommendedPosts();



    @Select(POST_SELECT +

            "WHERE p.audit_status = 1 AND p.board_id = #{boardId} " +

            "ORDER BY (replyCount * 2 + IFNULL(p.like_count, 0) + IFNULL(p.favorite_count, 0)) DESC, " +

            "p.view_count DESC, p.created_at DESC LIMIT #{limit}")

    List<Post> findRecommendedByBoard(@Param("boardId") Long boardId, @Param("limit") int limit);



    @Select("<script>" + POST_SELECT +

            "WHERE p.audit_status = 1 " +

            "<if test='keyword != null and keyword != \"\"'>" +

            " AND <choose>" +

            "<when test='scope == \"title\"'>p.title LIKE CONCAT('%',#{keyword},'%') ESCAPE '\\\\'</when>" +

            "<when test='scope == \"content\"'>p.content LIKE CONCAT('%',#{keyword},'%') ESCAPE '\\\\'</when>" +

            "<when test='scope == \"username\"'>u.username LIKE CONCAT('%',#{keyword},'%') ESCAPE '\\\\'</when>" +

            "<when test='scope == \"tag\"'>p.tags LIKE CONCAT('%',#{keyword},'%') ESCAPE '\\\\'</when>" +

            "<otherwise>(p.title LIKE CONCAT('%',#{keyword},'%') ESCAPE '\\\\' " +

            " OR p.content LIKE CONCAT('%',#{keyword},'%') ESCAPE '\\\\' " +

            " OR u.username LIKE CONCAT('%',#{keyword},'%') ESCAPE '\\\\' " +

            " OR p.tags LIKE CONCAT('%',#{keyword},'%') ESCAPE '\\\\')</otherwise>" +

            "</choose>" +

            "</if>" +

            "<if test='boardId != null'> AND p.board_id = #{boardId}</if>" +

            " ORDER BY p.created_at " +

            "<choose><when test='sort == \"asc\"'>ASC</when><otherwise>DESC</otherwise></choose> " +

            "LIMIT #{limit} OFFSET #{offset}" +

            "</script>")

    List<Post> searchPublicPaged(@Param("keyword") String keyword,

                                 @Param("scope") String scope,

                                 @Param("sort") String sort,

                                 @Param("boardId") Long boardId,

                                 @Param("offset") int offset,

                                 @Param("limit") int limit);



    @Select("<script>SELECT COUNT(*) FROM posts p " +

            "LEFT JOIN users u ON p.user_id = u.id " +

            "WHERE p.audit_status = 1 " +

            "<if test='keyword != null and keyword != \"\"'>" +

            " AND <choose>" +

            "<when test='scope == \"title\"'>p.title LIKE CONCAT('%',#{keyword},'%') ESCAPE '\\\\'</when>" +

            "<when test='scope == \"content\"'>p.content LIKE CONCAT('%',#{keyword},'%') ESCAPE '\\\\'</when>" +

            "<when test='scope == \"username\"'>u.username LIKE CONCAT('%',#{keyword},'%') ESCAPE '\\\\'</when>" +

            "<when test='scope == \"tag\"'>p.tags LIKE CONCAT('%',#{keyword},'%') ESCAPE '\\\\'</when>" +

            "<otherwise>(p.title LIKE CONCAT('%',#{keyword},'%') ESCAPE '\\\\' " +

            " OR p.content LIKE CONCAT('%',#{keyword},'%') ESCAPE '\\\\' " +

            " OR u.username LIKE CONCAT('%',#{keyword},'%') ESCAPE '\\\\' " +

            " OR p.tags LIKE CONCAT('%',#{keyword},'%') ESCAPE '\\\\')</otherwise>" +

            "</choose>" +

            "</if>" +

            "<if test='boardId != null'> AND p.board_id = #{boardId}</if>" +

            "</script>")

    int countSearchPublic(@Param("keyword") String keyword,

                          @Param("scope") String scope,

                          @Param("boardId") Long boardId);



    @Select(POST_SELECT +

            "WHERE p.user_id = #{userId} ORDER BY p.created_at DESC LIMIT 20")

    List<Post> findByUserId(Long userId);



    @Select("SELECT COUNT(*) FROM posts")

    int countAll();

    @Select("SELECT COUNT(*) FROM posts WHERE audit_status = 1")
    int countApproved();



    @Select("SELECT COUNT(*) FROM posts WHERE board_id = #{boardId}")

    int countByBoardId(Long boardId);



    @Select("SELECT b.name AS board_name, COUNT(p.id) AS post_count " +

            "FROM boards b LEFT JOIN posts p ON p.board_id = b.id AND p.audit_status = 1 " +

            "GROUP BY b.id, b.name ORDER BY post_count DESC")

    List<Map<String, Object>> countPostsByBoard();



    @Insert("INSERT INTO posts(board_id, user_id, title, content, reward_points, is_top, is_essence, audit_status, tags) " +

            "VALUES(#{boardId}, #{userId}, #{title}, #{content}, #{rewardPoints}, #{isTop}, #{isEssence}, #{auditStatus}, #{tags})")

    @Options(useGeneratedKeys = true, keyProperty = "id")

    int insert(Post post);



    @Update("UPDATE posts SET view_count = view_count + 1 WHERE id = #{id}")

    int increaseViewCount(Long id);



    @Update("UPDATE posts SET is_top = #{isTop} WHERE id = #{id}")

    int updateTop(@Param("id") Long id, @Param("isTop") Integer isTop);



    @Update("UPDATE posts SET is_essence = #{isEssence} WHERE id = #{id}")

    int updateEssence(@Param("id") Long id, @Param("isEssence") Integer isEssence);



    @Update("UPDATE posts SET audit_status = #{auditStatus} WHERE id = #{id}")

    int updateAuditStatus(@Param("id") Long id, @Param("auditStatus") Integer auditStatus);



    @Update("UPDATE posts SET bounty_claimed = 1 WHERE id = #{id}")

    int markBountyClaimed(Long id);



    @Update("UPDATE posts SET title = #{title}, content = #{content}, tags = #{tags}, " +

            "reward_points = #{rewardPoints} WHERE id = #{id}")

    int updateContent(Post post);



    @Delete("DELETE FROM posts WHERE id = #{id}")

    int delete(Long id);

}


