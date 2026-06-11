package org.example.webfinalwork.mapper;

import org.apache.ibatis.annotations.*;
import org.example.webfinalwork.entity.User;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper {
    
    @Select("SELECT * FROM users WHERE username = #{username}")
    User findByUsername(String username);
    
    @Select("SELECT * FROM users WHERE id = #{id}")
    User findById(Long id);
    
    @Select("SELECT * FROM users ORDER BY created_at DESC")
    List<User> findAll();

    @Select("<script>SELECT * FROM users WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            " AND (username LIKE CONCAT('%',#{keyword},'%') OR email LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "<if test='role != null and role != \"\"'> AND role = #{role}</if>" +
            "<if test='status != null'> AND status = #{status}</if>" +
            " ORDER BY created_at DESC LIMIT #{limit} OFFSET #{offset}</script>")
    List<User> findAdminPaged(@Param("keyword") String keyword,
                              @Param("role") String role,
                              @Param("status") Integer status,
                              @Param("offset") int offset,
                              @Param("limit") int limit);

    @Select("<script>SELECT COUNT(*) FROM users WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            " AND (username LIKE CONCAT('%',#{keyword},'%') OR email LIKE CONCAT('%',#{keyword},'%'))" +
            "</if>" +
            "<if test='role != null and role != \"\"'> AND role = #{role}</if>" +
            "<if test='status != null'> AND status = #{status}</if></script>")
    int countAdmin(@Param("keyword") String keyword,
                   @Param("role") String role,
                   @Param("status") Integer status);
    
    @Select("SELECT COUNT(*) FROM users")
    int countAll();
    
    @Select("SELECT COUNT(*) FROM users WHERE DATE(last_login) = CURDATE()")
    int countTodayLogin();

    @Select("SELECT DATE(created_at) AS statDate, COUNT(*) AS cnt FROM users " +
            "WHERE created_at >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) " +
            "GROUP BY DATE(created_at) ORDER BY statDate")
    List<Map<String, Object>> countNewUsersLast7Days();
    
    @Insert("INSERT INTO users(username, password, email, phone, work_nature, work_location, contact_info, role, points) " +
            "VALUES(#{username}, #{password}, #{email}, #{phone}, #{workNature}, #{workLocation}, #{contactInfo}, #{role}, #{points})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);
    
    @Update("UPDATE users SET last_login = NOW() WHERE id = #{id}")
    int updateLastLogin(Long id);
    
    @Update("UPDATE users SET points = points + #{points} WHERE id = #{id}")
    int addPoints(@Param("id") Long id, @Param("points") Integer points);
    
    @Update("UPDATE users SET status = #{status} WHERE id = #{id}")
    int updateStatus(User user);
    
    @Update("UPDATE users SET points = #{points} WHERE id = #{id}")
    int updatePoints(@Param("id") Long id, @Param("points") Integer points);

    @Update("UPDATE users SET experience = #{experience}, user_level = #{userLevel} WHERE id = #{id}")
    int updateExperienceAndLevel(@Param("id") Long id,
                                 @Param("experience") int experience,
                                 @Param("userLevel") int userLevel);

    @Update("UPDATE users SET username = #{username} WHERE id = #{id}")
    int updateUsername(User user);

    @Update("UPDATE users SET avatar = #{avatar} WHERE id = #{id}")
    int updateAvatar(User user);

    @Update("UPDATE users SET avatar_frame = #{frame} WHERE id = #{id}")
    int updateAvatarFrame(@Param("id") Long id, @Param("frame") String frame);

    @Update("UPDATE users SET display_badge = #{badge} WHERE id = #{id}")
    int updateDisplayBadge(@Param("id") Long id, @Param("badge") String badge);

    @Update("UPDATE users SET bio = #{bio} WHERE id = #{id}")
    int updateBio(User user);

    @Update("UPDATE users SET email = #{email}, phone = #{phone}, work_nature = #{workNature}, " +
            "work_location = #{workLocation}, contact_info = #{contactInfo} WHERE id = #{id}")
    int updateProfileDetails(User user);

    @Update("UPDATE users SET password = #{password} WHERE id = #{id}")
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    @Select("SELECT COUNT(*) FROM users WHERE username = #{username} AND id != #{excludeId}")
    int countByUsernameExcludeId(@Param("username") String username, @Param("excludeId") Long excludeId);

    @Select("SELECT username FROM users WHERE status = 1 AND username LIKE CONCAT(#{keyword}, '%') " +
            "ORDER BY username LIMIT 8")
    List<String> searchUsernames(@Param("keyword") String keyword);

    @Select("SELECT * FROM users WHERE status = 1 AND username LIKE CONCAT('%', #{keyword}, '%') ESCAPE '\\\\' " +
            "ORDER BY username LIMIT #{limit}")
    List<User> searchPublic(@Param("keyword") String keyword, @Param("limit") int limit);

    @Select("SELECT id FROM users WHERE role = 'ADMIN' AND status = 1")
    List<Long> findAdminIds();

    @Update("UPDATE users SET role = #{role} WHERE id = #{id}")
    int updateRole(@Param("id") Long id, @Param("role") String role);

    @Select("SELECT * FROM users WHERE status = 1 AND role != 'ADMIN' ORDER BY points DESC, id ASC LIMIT #{limit}")
    List<User> findLeaderboard(@Param("limit") int limit);

    @Select("SELECT COUNT(*) + 1 FROM users WHERE status = 1 AND role != 'ADMIN' " +
            "AND (points > #{points} OR (points = #{points} AND id < #{userId}))")
    int countRankAbove(@Param("userId") Long userId, @Param("points") int points);
}