package com.example.pbw_tubes.comments;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.pbw_tubes.dto.CommentDto;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcCommentRepository implements CommentRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<CommentDto> commentDtoMapper = (rs, rowNum) -> {
        CommentDto dto = new CommentDto();
        dto.setId(rs.getInt("id"));
        dto.setUserId(rs.getInt("user_id"));
        dto.setMemeId(rs.getInt("meme_id"));
        dto.setContent(rs.getString("content"));
        dto.setMediaFileUrl(rs.getString("media_file_url"));

        String typeStr = rs.getString("media_type");
        if (typeStr != null)
            dto.setMediaType(Comment.CommentMediaType.valueOf(typeStr));

        dto.setUpvoteCount(rs.getInt("upvote_count"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null)
            dto.setCreatedAt(createdAt.toLocalDateTime());

        // user udah pernah like blm
        dto.setLikedByCurrentUser(rs.getBoolean("is_liked"));

        dto.setUsername(rs.getString("username"));
        // MASIH BLM FIX BLM ADA DDL
        dto.setUserProfilePic(rs.getString("profile_pic"));
    
        return dto;
    };

    private final RowMapper<Comment> commentRowMapper = (rs, rowNum) -> {
        Comment comment = new Comment();
        comment.setId(rs.getInt("id"));
        comment.setUserId(rs.getInt("user_id"));
        comment.setMemeId(rs.getInt("meme_id"));
        comment.setContent(rs.getString("content"));
        comment.setUpvoteCount(rs.getInt("upvote_count"));
        comment.setMediaFilePath(rs.getString("media_file_path"));
        comment.setMediaFileUrl(rs.getString("media_file_url"));

        String typeStr = rs.getString("media_type");
        if (typeStr != null) {
            comment.setMediaType(Comment.CommentMediaType.valueOf(typeStr));
        }

        comment.setActive(rs.getBoolean("is_active"));
        comment.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        if (rs.getTimestamp("updated_at") != null) {
            comment.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        return comment;
    };

    @Override
    public List<CommentDto> findByMemeId(Integer memeId, Integer currentUserId) {
        String sql = """
                    SELECT c.*, u.username, u.profile_pic,
                        (SELECT COUNT(*) > 0 FROM comment_votes cv WHERE cv.comment_id = c.id AND cv.user_id = ?) AS is_liked
                    FROM comments c
                    JOIN users u ON c.user_id = u.id
                    WHERE c.meme_id = ? AND c.is_active = TRUE
                    ORDER BY c.created_at ASC
                """;
        return jdbcTemplate.query(sql, commentDtoMapper, currentUserId, memeId);
    }

    @Override
    public List<CommentDto> findByMemeIdTopSorted(Integer memeId, Integer currentUserId) {
        String sql = """
                    SELECT c.*, u.username, u.profile_pic,
                        (SELECT COUNT(*) > 0 FROM comment_votes cv WHERE cv.comment_id = c.id AND cv.user_id = ?) AS is_liked
                    FROM comments c
                    JOIN users u ON c.user_id = u.id
                    WHERE c.meme_id = ? AND c.is_active = TRUE
                    ORDER BY c.upvote_count DESC, c.created_at ASC
                """;
        return jdbcTemplate.query(sql, commentDtoMapper, currentUserId, memeId);
    }

    @Override
    public Comment save(Comment comment) {
        if (comment.getId() == null) {
            return insert(comment);
        } else {
            return comment;
        }
    }

    // TODO : buat yang update kalo keburu wkkwkw
    private Comment insert(Comment comment) {
        // ada sintaks ?:: itu buat enumerasi dari java ke postgres soalnya dia rewel
        // urusan enum
        String sql = "INSERT INTO comments (user_id, meme_id, content, upvote_count, media_file_path, media_file_url, media_type, is_active) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?::comment_media_type, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            // returnnya harus dibuat hanya id aja soalnya aslinya di postgre returnnya
            // sebaris full
            PreparedStatement ps = connection.prepareStatement(sql, new String[] { "id" });
            ps.setInt(1, comment.getUserId());
            ps.setInt(2, comment.getMemeId());
            ps.setString(3, comment.getContent());
            ps.setInt(4, comment.getUpvoteCount());
            ps.setString(5, comment.getMediaFilePath());
            ps.setString(6, comment.getMediaFileUrl());
            if (comment.getMediaType() != null) {
                ps.setString(7, comment.getMediaType().name());
            } else {
                ps.setString(7, null);
            }
            ps.setBoolean(8, comment.isActive());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            comment.setId(keyHolder.getKey().intValue());
        }

        // update comment count di meme
        String updateMemeSql = "UPDATE memes SET comment_count = comment_count + 1 WHERE id = ?";
        jdbcTemplate.update(updateMemeSql, comment.getMemeId());

        return comment;
    }

    @Override
    public Optional<Comment> findById(Integer id) {
        try {
            return Optional.ofNullable(jdbcTemplate
                    .queryForObject("SELECT * FROM comments WHERE id = ? AND is_active = TRUE", commentRowMapper, id));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public int delete(Integer id) {
        try {
            Integer memeId = jdbcTemplate.queryForObject("SELECT meme_id FROM comments WHERE id = ?", Integer.class,
                    id);
            int rows = jdbcTemplate.update("UPDATE comments SET is_active = FALSE WHERE id = ?", id);
            if (rows > 0 && memeId != null)
                jdbcTemplate.update("UPDATE memes SET comment_count = comment_count - 1 WHERE id = ?", memeId);
            return rows;
        } catch (Exception e) {
            return 0;
        }
    }

    // mirip konsep transaksi kehidupan nyata yang kalo gagal (exception)bisa
    // rollback ke state sblmnya
    @Override
    @Transactional
    public boolean toggleUpvote(Integer userId, Integer commentId) {
        if (hasUserVoted(userId, commentId)) {// cek dulu udah pernah upvote blm
            // hapus dari comment vote
            jdbcTemplate.update("DELETE FROM comment_votes WHERE user_id = ? AND comment_id = ?", userId, commentId);
            // turunin total vote dari comment
            jdbcTemplate.update("UPDATE comments SET upvote_count = upvote_count - 1 WHERE id = ?", commentId);
            return false; // false artinya unliked
        } else {
            // kalo belum pernah baru insert
            jdbcTemplate.update("INSERT INTO comment_votes (user_id, comment_id) VALUES (?, ?)", userId, commentId);
            // update juga di commentnya
            jdbcTemplate.update("UPDATE comments SET upvote_count = upvote_count + 1 WHERE id = ?", commentId);
            return true; // true artinya liked
        }
    }

    @Override
    public boolean hasUserVoted(Integer userId, Integer commentId) {
        String sql = "SELECT COUNT(*) FROM comment_votes WHERE user_id = ? AND comment_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId, commentId);
        return count != null && count > 0;
    }
}