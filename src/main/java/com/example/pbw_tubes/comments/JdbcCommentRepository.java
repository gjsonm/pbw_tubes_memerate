package com.example.pbw_tubes.comments;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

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

        //update comment count di meme
        String updateMemeSql = "UPDATE memes SET comment_count = comment_count + 1 WHERE id = ?";
        jdbcTemplate.update(updateMemeSql, comment.getMemeId());

        return comment;
    }

    @Override
    public Optional<Comment> findById(Integer id) {
        String sql = "SELECT * FROM comments WHERE id = ? AND is_active = TRUE";
        try {
            Comment comment = jdbcTemplate.queryForObject(sql, commentRowMapper, id);
            return Optional.ofNullable(comment);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<Comment> findByMemeId(Integer memeId) {
        String sql = "SELECT * FROM comments WHERE meme_id = ? AND is_active = TRUE ORDER BY created_at ASC";
        return jdbcTemplate.query(sql, commentRowMapper, memeId);
    }

    @Override
    public List<Comment> findByMemeIdTopSorted(Integer memeId) {
        String sql = "SELECT * FROM comments WHERE meme_id = ? AND is_active = TRUE ORDER BY upvote_count DESC";
        return jdbcTemplate.query(sql, commentRowMapper, memeId);
    }

    @Override
    public int delete(Integer id) {
        String sql = "UPDATE comments SET is_active = FALSE WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    // mirip konsep transaksi kehidupan nyata yang kalo gagal (exception)bisa
    // rollback ke state sblmnya
    @Override
    @Transactional
    public boolean toggleUpvote(Integer userId, Integer commentId) {
        try {
            if (hasUserVoted(userId, commentId)) { // cek dulu udah pernah upvote blm
                // hapus dari comment vote
                String deleteSql = "DELETE FROM comment_votes WHERE user_id = ? AND comment_id = ?";
                jdbcTemplate.update(deleteSql, userId, commentId);
                // turunin total vote dari comment
                String decrementSql = "UPDATE comments SET upvote_count = upvote_count - 1 WHERE id = ?";
                jdbcTemplate.update(decrementSql, commentId);

                return false; // false artinya kita abis unvote
            } else {
                // kalo belum pernah baru insert
                String insertSql = "INSERT INTO comment_votes (user_id, comment_id) VALUES (?, ?)";
                jdbcTemplate.update(insertSql, userId, commentId);

                // update juga di commentnya
                String incrementSql = "UPDATE comments SET upvote_count = upvote_count + 1 WHERE id = ?";
                jdbcTemplate.update(incrementSql, commentId);

                return true; // true artinya liked
            }
        } catch (DuplicateKeyException e) {
            // kalo gagal hard delete kan pknya composite jadi aman harusnya
            String deleteHistorySql = "DELETE FROM comment_votes WHERE user_id = ? AND comment_id = ?";
            jdbcTemplate.update(deleteHistorySql, userId, commentId);

            // jgn lupa update di table commentnya juga
            String updateCountSql = "UPDATE comments SET upvote_count = upvote_count - 1 WHERE id = ?";
            jdbcTemplate.update(updateCountSql, commentId);

            return false;
        }
    }

    @Override
    public boolean hasUserVoted(Integer userId, Integer commentId) {
        String sql = "SELECT COUNT(*) FROM comment_votes WHERE user_id = ? AND comment_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId, commentId);
        return count != null && count > 0;
    }
}