package com.example.pbw_tubes.memes;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcMemeRepository implements MemeRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // mapping dari result set ke object Meme
    private RowMapper<Meme> memeRowMapper = (rs, rowNum) -> {
        Meme meme = new Meme();
        meme.setId(rs.getInt("id"));
        meme.setUserId(rs.getInt("user_id"));
        meme.setCategoryId(rs.getObject("category_id") != null ? rs.getInt("category_id") : null);
        meme.setTitle(rs.getString("title"));
        meme.setCaption(rs.getString("caption"));
        meme.setFilePath(rs.getString("file_path"));
        meme.setFileUrl(rs.getString("file_url"));

        // ubah dari string di db ke enum di java
        String mediaTypeStr = rs.getString("media_type");
        if (mediaTypeStr != null) {
            meme.setMediaType(Meme.MediaType.valueOf(mediaTypeStr));
        }

        meme.setContentType(rs.getString("content_type"));
        meme.setFileSize(rs.getLong("file_size"));
        meme.setUpvoteCount(rs.getInt("upvote_count"));
        meme.setDownvoteCount(rs.getInt("downvote_count"));
        meme.setCommentCount(rs.getInt("comment_count"));
        meme.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        meme.setLocked(rs.getBoolean("is_locked"));
        meme.setActive(rs.getBoolean("is_active")); // soft delete

        // updated_at boleh null kalo blm diupdate
        if (rs.getTimestamp("updated_at") != null) {
            meme.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        return meme;
    };

    @Override
    public List<Meme> findAll() {
        String sql = "SELECT * FROM memes WHERE is_active = TRUE ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, memeRowMapper);
    }

    @Override
    public Optional<Meme> findById(Integer id) {
        String sql = "SELECT * FROM memes WHERE id = ? AND is_active = TRUE";
        try {
            Meme meme = jdbcTemplate.queryForObject(sql, memeRowMapper, id);
            return Optional.ofNullable(meme);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    // kalo blom ada id insert ke db kalo ada update aja
    @Override
    public Meme save(Meme meme) {
        if (meme.getId() == null) {
            return insert(meme);
        } else {
            return update(meme);
        }
    }

    private Meme insert(Meme meme) {
        // sintaks ?:: biar di psotgre tau itu bukan string biasa tapi enum (emang gitu
        // sintaksnya) misal "IMAGE::media_type", bair ga error
        String sql = "INSERT INTO memes (user_id, category_id, title, caption, file_path, file_url, media_type, content_type, file_size, is_locked, is_active) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?::media_type, ?, ?, ?, ?)";

        // buat ambil primary key setelah query insert tanpa perlu query select lagi
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, meme.getUserId());
            ps.setObject(2, meme.getCategoryId());
            ps.setString(3, meme.getTitle());
            ps.setString(4, meme.getCaption());
            ps.setString(5, meme.getFilePath());
            ps.setString(6, meme.getFileUrl());
            ps.setString(7, meme.getMediaType().name());
            ps.setString(8, meme.getContentType());
            ps.setLong(9, meme.getFileSize());
            ps.setBoolean(10, meme.isLocked());
            ps.setBoolean(11, meme.isActive());
            return ps;
        }, keyHolder);

        // ambil id yg baru digenerate sama db
        if (keyHolder.getKey() != null) {
            meme.setId(keyHolder.getKey().intValue());
        }
        return meme;
    }

    // cuma buat update metadata meme (judul/caption/category), update file dll
    // diatasin di service
    private Meme update(Meme meme) {
        String sql = "UPDATE memes SET category_id=?, title=?, caption=?, updated_at=CURRENT_TIMESTAMP WHERE id=?";
        jdbcTemplate.update(sql,
                meme.getCategoryId(),
                meme.getTitle(),
                meme.getCaption(),
                meme.getId());
        return meme;
    }

    @Override
    public int delete(Integer id) {
        // soft delete, masih simpen data
        String sql = "UPDATE memes SET is_active = FALSE WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    @Override
    public List<Meme> findTop10Trending() {
        String sql = "SELECT * FROM memes WHERE is_active = TRUE ORDER BY upvote_count DESC LIMIT 10";
        return jdbcTemplate.query(sql, memeRowMapper);
    }

    @Override
    public List<Meme> findByUserId(Integer userId) {
        String sql = "SELECT * FROM memes WHERE user_id = ? AND is_active = TRUE ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, memeRowMapper, userId);
    }

    // buat search bar
    public List<Meme> searchByTitle(String keyword) {
        String sql = "SELECT * FROM memes WHERE LOWER(title) LIKE LOWER(?) AND is_active = TRUE ORDER BY created_at DESC";
        String searchPattern = "%" + keyword + "%";
        return jdbcTemplate.query(sql, memeRowMapper, searchPattern);
    }

    // search bar by upvote
    public List<Meme> searchByTitleOrderByUpvote(String keyword) {
        String sql = "SELECT * FROM memes WHERE LOWER(title) LIKE LOWER(?) AND is_active = TRUE ORDER BY upvote_count DESC";

        String searchPattern = "%" + keyword + "%";
        return jdbcTemplate.query(sql, memeRowMapper, searchPattern);
    }

    // buat cari bedasarkan kategori sorted by date
    public List<Meme> findByCategoryId(Integer categoryId) {
        String sql = "SELECT * FROM memes WHERE category_id = ? AND is_active = TRUE ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, memeRowMapper, categoryId);
    }

    // cari bedasarkan kategori sorted by upvote
    public List<Meme> findByCategoryIdOrderByUpvote(Integer categoryId) {
        String sql = "SELECT * FROM memes WHERE category_id = ? AND is_active = TRUE ORDER BY upvote_count DESC";

        return jdbcTemplate.query(sql, memeRowMapper, categoryId);
    }

    // buat cari bedasarkan tag
    public List<Meme> findByTagId(Integer tagId) {
        String sql = "SELECT m.* FROM memes m JOIN meme_tags mt ON m.id = mt.meme_id WHERE mt.tag_id = ? AND m.is_active = TRUE ORDER BY m.created_at DESC";
        return jdbcTemplate.query(sql, memeRowMapper, tagId);
    }

    public List<Meme> findByTagIdOrderByUpvote(Integer categoryId) {
        String sql = "SELECT m.* FROM memes m JOIN meme_tags mt ON m.id = mt.meme_id WHERE mt.tag_id = ? AND m.is_active = TRUE ORDER BY m.upvote_count DESC";

        return jdbcTemplate.query(sql, memeRowMapper, categoryId);
    }

    // untuk lock kolom komentar oleh admint, gabisa komen lagi
    public void updateLockStatus(Integer memeId, boolean isLocked) {
        String sql = "UPDATE memes SET is_locked = ? WHERE id = ?";
        jdbcTemplate.update(sql, isLocked, memeId);
    }
}