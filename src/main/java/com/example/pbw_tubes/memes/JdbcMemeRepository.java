package com.example.pbw_tubes.memes;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcMemeRepository implements MemeRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public JdbcMemeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // mapping dari result set ke object Meme
    private final RowMapper<Meme> memeRowMapper = (rs, rowNum) -> {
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
        meme.setLocked(rs.getBoolean("is_locked"));
        meme.setActive(rs.getBoolean("is_active")); // soft delete

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            meme.setCreatedAt(createdAt.toLocalDateTime());
        }

        // updated_at boleh null kalo blm diupdate
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            meme.setUpdatedAt(updatedAt.toLocalDateTime());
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
        LocalDateTime now = LocalDateTime.now();
        meme.setCreatedAt(now);
        meme.setUpdatedAt(now);

        // Tambahkan created_at dan updated_at ke query INSERT
        String sql = "INSERT INTO memes (user_id, category_id, title, caption, file_path, file_url, media_type, content_type, file_size, is_locked, is_active, created_at, updated_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?::media_type, ?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        try {
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, new String[] { "id" });
                // Debug log
                System.out.println("DEBUG INSERT MEME: " + meme.getTitle());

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

                // Set Timestamp manual agar sinkron
                ps.setTimestamp(12, Timestamp.valueOf(meme.getCreatedAt()));
                ps.setTimestamp(13, Timestamp.valueOf(meme.getUpdatedAt()));

                return ps;
            }, keyHolder);
        } catch (Exception e) {
            System.err.println("ERROR SAAT INSERT KE DATABASE:");
            e.printStackTrace();
            throw new RuntimeException("Gagal menyimpan ke database: " + e.getMessage());
        }

        // ambil id yg baru digenerate sama db
        if (keyHolder.getKey() != null) {
            meme.setId(keyHolder.getKey().intValue());
        }
        return meme;
    }

    // cuma buat update metadata meme (judul/caption/category), update file dll
    private Meme update(Meme meme) {
        String sql = "UPDATE memes SET category_id=?, title=?, caption=?, is_locked=?, updated_at=CURRENT_TIMESTAMP WHERE id=?";
        jdbcTemplate.update(sql,
                meme.getCategoryId(),
                meme.getTitle(),
                meme.getCaption(),
                meme.isLocked(),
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
    @Override
    public List<Meme> searchByTitle(String keyword) {
        String sql = "SELECT * FROM memes WHERE LOWER(title) LIKE LOWER(?) AND is_active = TRUE ORDER BY created_at DESC";
        String searchPattern = "%" + keyword + "%";
        return jdbcTemplate.query(sql, memeRowMapper, searchPattern);
    }

    // search bar by upvote
    @Override
    public List<Meme> searchByTitleOrderByUpvote(String keyword) {
        String sql = "SELECT * FROM memes WHERE LOWER(title) LIKE LOWER(?) AND is_active = TRUE ORDER BY upvote_count DESC";
        String searchPattern = "%" + keyword + "%";
        return jdbcTemplate.query(sql, memeRowMapper, searchPattern);
    }

    // buat cari bedasarkan kategori sorted by date
    @Override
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
    @Override
    public List<Meme> findByTagId(Integer tagId) {
        String sql = "SELECT m.* FROM memes m JOIN meme_tags mt ON m.id = mt.meme_id WHERE mt.tag_id = ? AND m.is_active = TRUE ORDER BY m.created_at DESC";
        return jdbcTemplate.query(sql, memeRowMapper, tagId);
    }

    // cari bedasarkan id tp by upvote
    @Override
    public List<Meme> findByTagIdOrderByUpvote(Integer tagId) {
        String sql = "SELECT m.* FROM memes m JOIN meme_tags mt ON m.id = mt.meme_id WHERE mt.tag_id = ? AND m.is_active = TRUE ORDER BY m.upvote_count DESC";
        return jdbcTemplate.query(sql, memeRowMapper, tagId);
    }

    // untuk lock kolom komentar oleh admint, gabisa komen lagi
    @Override
    public void updateLockStatus(Integer memeId, boolean isLocked) {
        String sql = "UPDATE memes SET is_locked = ? WHERE id = ?";
        jdbcTemplate.update(sql, isLocked, memeId);
    }

    // buat ngesaved /bookmark lah mirip di ig sama tiktok
    @Override
    public void saveMeme(Integer userId, Integer memeId) {
        // ON CONFLICT DO NOTHING tuh biar kalo user save 2x ga error
        String sql = "INSERT INTO saved_memes (user_id, meme_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
        jdbcTemplate.update(sql, userId, memeId);
    }

    // hard delete aja soalnya primary keynya composite, ga perlu soft delete
    @Override
    public void unsaveMeme(Integer userId, Integer memeId) {
        String sql = "DELETE FROM saved_memes WHERE user_id = ? AND meme_id = ?";
        jdbcTemplate.update(sql, userId, memeId);
    }

    // ambil meme buat fetching kalo cari profile trus saved
    @Override
    public List<Meme> findSavedMemesByUserId(Integer userId) {
        String sql = """
                    SELECT m.* FROM memes m
                    JOIN saved_memes sm ON m.id = sm.meme_id
                    WHERE sm.user_id = ? AND m.is_active = TRUE
                    ORDER BY sm.created_at DESC
                """;
        return jdbcTemplate.query(sql, memeRowMapper, userId);
    }

    // buat di frontend nampilih logo "bookmark" nyala ato mati
    @Override
    public boolean isSaved(Integer userId, Integer memeId) {
        String sql = "SELECT COUNT(*) FROM saved_memes WHERE user_id = ? AND meme_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId, memeId);
        return count != null && count > 0;
    }

    @Override
    @Transactional
    public boolean toggleUpvote(Integer userId, Integer memeId) {


        if (hasUserVoted(userId, memeId)) {
            //kalo udah pernah upvote meme hapus
            String deleteSql = "DELETE FROM votes WHERE user_id = ? AND meme_id = ?";
            jdbcTemplate.update(deleteSql, userId, memeId);

            // kurangin jumlah upvote di tabel memes
            String decrementSql = "UPDATE memes SET upvote_count = upvote_count - 1 WHERE id = ?";
            jdbcTemplate.update(decrementSql, memeId);

            return false; // false = statusnya unliked
        } else {
            String insertSql = "INSERT INTO votes (user_id, meme_id, vote_value) VALUES (?, ?, 1)";
            jdbcTemplate.update(insertSql, userId, memeId); //vote values nya 1 artinya upvote bukan downvote

            //tambahin jumlah upvote di table meme
            String incrementSql = "UPDATE memes SET upvote_count = upvote_count + 1 WHERE id = ?";
            jdbcTemplate.update(incrementSql, memeId);

            return true; // true = statusnya liked
        }
    }

    @Override
    public boolean hasUserVoted(Integer userId, Integer memeId) {
        String sql = "SELECT COUNT(*) FROM votes WHERE user_id = ? AND meme_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId, memeId);
        return count != null && count > 0;
    }
}