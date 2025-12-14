package com.example.pbw_tubes.memes;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.pbw_tubes.dto.MemeDto;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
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
        meme.setCommentCount(rs.getInt("comment_count"));
        meme.setLocked(rs.getBoolean("is_locked"));
        meme.setActive(rs.getBoolean("is_active")); // soft delete

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            meme.setCreatedAt(createdAt.toLocalDateTime());
        }

        return meme;
    };

    private final RowMapper<MemeDto> memeDtoMapper = (rs, rowNum) -> {
        MemeDto dto = new MemeDto();
        dto.setId(rs.getInt("id"));
        dto.setUserId(rs.getInt("user_id"));
        dto.setTitle(rs.getString("title"));
        dto.setCaption(rs.getString("caption"));
        dto.setFileUrl(rs.getString("file_url"));

        // ubah dari string di db ke enum di java
        String mediaTypeStr = rs.getString("media_type");
        if (mediaTypeStr != null)
            dto.setMediaType(Meme.MediaType.valueOf(mediaTypeStr));

        dto.setUpvoteCount(rs.getInt("upvote_count"));
        dto.setCommentCount(rs.getInt("comment_count"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null)
            dto.setCreatedAt(createdAt.toLocalDateTime());

        // status meme udah pernah di like / di save dari user ga
        dto.setLikedByCurrentUser(rs.getBoolean("is_liked"));
        dto.setSavedByCurrentUser(rs.getBoolean("is_saved"));

        // siapa yang upload
        dto.setUsername(rs.getString("username"));
        dto.setUserProfilePic(rs.getString("profile_pic"));

        // category dari meme
        dto.setCategoryName(rs.getString("category_name"));

        // mengambil string tag
        String tagsStr = rs.getString("tags_agg");
        if (tagsStr != null && !tagsStr.isEmpty()) {
            dto.setTags(Arrays.asList(tagsStr.split(",")));
        } else {
            dto.setTags(new ArrayList<>());
        }
        dto.setLocked(rs.getBoolean("is_locked"));

        return dto;
    };

    private final RowMapper<MemeDto> memeDtoRowMapper = (rs, rowNum) -> {
        MemeDto dto = new MemeDto();
        dto.setId(rs.getInt("id"));
        dto.setUserId(rs.getInt("user_id"));
        dto.setTitle(rs.getString("title"));
        dto.setCaption(rs.getString("caption"));
        dto.setFileUrl(rs.getString("file_url"));
        dto.setContentType(rs.getString("content_type"));

        // ubah dari string di db ke enum di java
        String mediaTypeStr = rs.getString("media_type");
        if (mediaTypeStr != null) {
            dto.setMediaType(Meme.MediaType.valueOf(mediaTypeStr));
        }

        // banyak upvote sama komen
        dto.setUpvoteCount(rs.getInt("upvote_count"));
        dto.setCommentCount(rs.getInt("comment_count"));

        // siapa yang upload
        dto.setUsername(rs.getString("username"));
        dto.setUserProfilePic(rs.getString("profile_pic"));

        // category dari meme
        dto.setCategoryName(rs.getString("category_name"));

        dto.setLikedByCurrentUser(rs.getBoolean("liked_by_current_user"));
        dto.setSavedByCurrentUser(rs.getBoolean("saved_by_current_user"));
        dto.setLocked(rs.getBoolean("locked"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            dto.setCreatedAt(createdAt.toLocalDateTime());
        }

        // mengambil string tag
        String tagsJson = rs.getString("tags_json");
        if (tagsJson != null && tagsJson.startsWith("[")) {
            try {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                List<String> tagsList = mapper.readValue(tagsJson,
                        mapper.getTypeFactory().constructCollectionType(List.class, String.class));
                dto.setTags(tagsList);
            } catch (Exception e) {
                // fallback jika parsing gagal
                dto.setTags(List.of());
            }
        } else {
            dto.setTags(List.of());
        }

        return dto;
    };

    // query yang udah di join biar tar user req api sekali aja udah jebret semua
    // data ada, ini juga jadi base lain buat query lainnya biar sama
    private String getBaseDtoQuery() {
        return """
                    SELECT m.*, u.username, u.profile_pic, c.name AS category_name,
                        (SELECT COUNT(*) > 0 FROM votes v WHERE v.meme_id = m.id AND v.user_id = ?) AS is_liked,
                        (SELECT COUNT(*) > 0 FROM saved_memes s WHERE s.meme_id = m.id AND s.user_id = ?) AS is_saved,
                        (
                            SELECT STRING_AGG(t.name, ',')
                            FROM tags t
                            JOIN meme_tags mt ON t.id = mt.tag_id
                            WHERE mt.meme_id = m.id
                        ) AS tags_agg
                    FROM memes m
                    JOIN users u ON m.user_id = u.id
                    LEFT JOIN categories c ON m.category_id = c.id
                    WHERE m.is_active = TRUE
                """;
    }

    // ini find memenya bedasarkan tanggalnya
    @Override
    public List<MemeDto> findAllForFeed(Integer currentUserId) {
        String sql = getBaseDtoQuery() + " ORDER BY m.created_at DESC";
        return jdbcTemplate.query(sql, memeDtoMapper, currentUserId, currentUserId);
    }

    public List<MemeDto> findAllForFeed(Integer currentUserId, String categoryName) {
        String sql = getBaseDtoQuery();
        if (categoryName != null && !categoryName.isEmpty() && !categoryName.equalsIgnoreCase("All")) {
            sql += " AND c.name = ? ORDER BY m.created_at DESC";
            return jdbcTemplate.query(sql, memeDtoMapper, currentUserId, currentUserId, categoryName);
        }
        sql += " ORDER BY m.created_at DESC";
        return jdbcTemplate.query(sql, memeDtoMapper, currentUserId, currentUserId);
    }

    @Override
    public List<MemeDto> findTrending(Integer currentUserId) {
        String sql = getBaseDtoQuery() + " ORDER BY m.upvote_count DESC LIMIT 10";
        return jdbcTemplate.query(sql, memeDtoMapper, currentUserId, currentUserId);
    }

    @Override
    public List<MemeDto> findRandom(Integer currentUserId, int limit) {
        String sql = getBaseDtoQuery() + " ORDER BY RANDOM() LIMIT ?";
        return jdbcTemplate.query(sql, memeDtoMapper, currentUserId, currentUserId, limit);
    }

    @Override
    public Optional<Meme> findById(Integer id) {
        try {
            String sql = "SELECT * FROM memes WHERE id = ? AND is_active = TRUE";
            return Optional.ofNullable(jdbcTemplate.queryForObject(sql, memeRowMapper, id));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public MemeDto findDetailById(Integer memeId, Integer currentUserId) {
        String sql = getBaseDtoQuery() + " AND m.id = ?";
        return jdbcTemplate.queryForObject(sql, memeDtoMapper, currentUserId, currentUserId, memeId);
    }

    // kalo blom ada id insert ke db kalo ada update aja
    @Override
    public Meme save(Meme meme) {
        if (meme.getId() == null)
            return insert(meme);
        else
            return update(meme);
    }

    private Meme insert(Meme meme) {
        LocalDateTime now = LocalDateTime.now();
        meme.setCreatedAt(now);

        String sql = "INSERT INTO memes (user_id, category_id, title, caption, file_path, file_url, media_type, content_type, file_size, is_locked, is_active, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?::media_type, ?, ?, ?, ?, ?)";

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
                ps.setTimestamp(12, Timestamp.valueOf(meme.getCreatedAt()));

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
        String sql = "UPDATE memes SET category_id=?, title=?, caption=?, is_locked=? WHERE id=?";
        jdbcTemplate.update(sql, meme.getCategoryId(), meme.getTitle(), meme.getCaption(), meme.isLocked(),
                meme.getId());
        return meme;
    }

    @Override
    public int delete(Integer id) {
        return jdbcTemplate.update("UPDATE memes SET is_active = FALSE WHERE id = ?", id);
    }

    @Override
    public List<Meme> findByUserId(Integer userId) {
        String sql = "SELECT * FROM memes WHERE user_id = ? AND is_active = TRUE ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, memeRowMapper, userId);
    }

    // buat search bar
    @Override
    public List<MemeDto> searchByTitle(String keyword, Integer currentUserId) {
        String sql = getBaseDtoQuery() + " AND LOWER(m.title) LIKE LOWER(?) ORDER BY m.created_at DESC";
        return jdbcTemplate.query(sql, memeDtoMapper, currentUserId, currentUserId, "%" + keyword + "%");
    }

    // search bar by upvote
    @Override
    public List<MemeDto> searchByTitleOrderByUpvote(String keyword, Integer currentUserId) {
        String sql = getBaseDtoQuery() + " AND LOWER(m.title) LIKE LOWER(?) ORDER BY m.upvote_count DESC";
        return jdbcTemplate.query(sql, memeDtoMapper, currentUserId, currentUserId, "%" + keyword + "%");
    }

    // buat cari bedasarkan kategori sorted by date
    @Override
    public List<MemeDto> findByCategoryId(Integer categoryId, Integer currentUserId) {
        String sql = getBaseDtoQuery() + " AND m.category_id = ? ORDER BY m.created_at DESC";
        return jdbcTemplate.query(sql, memeDtoMapper, currentUserId, currentUserId, categoryId);
    }

    // cari bedasarkan kategori sorted by upvote
    @Override
    public List<MemeDto> findByCategoryIdOrderByUpvote(Integer categoryId, Integer currentUserId) {
        String sql = getBaseDtoQuery() + " AND m.category_id = ? ORDER BY m.upvote_count DESC";
        return jdbcTemplate.query(sql, memeDtoMapper, currentUserId, currentUserId, categoryId);
    }

    // buat cari bedasarkan tag
    @Override
    public List<MemeDto> findByTagId(Integer tagId, Integer currentUserId) {
        // pake subquery EXISTS biar ga usah join manual (biar ga susah lagi query bisa
        // resused base dto query)
        String sql = getBaseDtoQuery()
                + " AND EXISTS (SELECT 1 FROM meme_tags mt WHERE mt.meme_id = m.id AND mt.tag_id = ?) ORDER BY m.created_at DESC";
        return jdbcTemplate.query(sql, memeDtoMapper, currentUserId, currentUserId, tagId);
    }

    // cari bedasarkan id tp by upvote
    @Override
    public List<MemeDto> findByTagIdOrderByUpvote(Integer tagId, Integer currentUserId) {
        String sql = getBaseDtoQuery()
                + " AND EXISTS (SELECT 1 FROM meme_tags mt WHERE mt.meme_id = m.id AND mt.tag_id = ?) ORDER BY m.upvote_count DESC";
        return jdbcTemplate.query(sql, memeDtoMapper, currentUserId, currentUserId, tagId);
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
        jdbcTemplate.update("INSERT INTO saved_memes (user_id, meme_id) VALUES (?, ?) ON CONFLICT DO NOTHING", userId,
                memeId);
    }

    // hard delete aja soalnya primary keynya composite, ga perlu soft delete
    @Override
    public void unsaveMeme(Integer userId, Integer memeId) {
        jdbcTemplate.update("DELETE FROM saved_memes WHERE user_id = ? AND meme_id = ?", userId, memeId);
    }

    // ambil meme buat fetching kalo cari profile trus saved
    @Override
    public List<MemeDto> findSavedMemesByUserId(Integer userId) {
        // Reuse DTO Mapper & Query, but modify WHERE clause
        String sql = """
                    SELECT m.*, u.username, u.profile_pic, c.name AS category_name,
                        TRUE AS is_saved, -- Karena di halaman saved, pasti saved=true
                        (SELECT COUNT(*) > 0 FROM votes v WHERE v.meme_id = m.id AND v.user_id = ?) AS is_liked,
                        (SELECT STRING_AGG(t.name, ',') FROM tags t JOIN meme_tags mt ON t.id = mt.tag_id WHERE mt.meme_id = m.id) AS tags_agg
                    FROM memes m
                    JOIN saved_memes sm ON m.id = sm.meme_id
                    JOIN users u ON m.user_id = u.id
                    LEFT JOIN categories c ON m.category_id = c.id
                    WHERE sm.user_id = ? AND m.is_active = TRUE
                    ORDER BY sm.created_at DESC
                """;
        return jdbcTemplate.query(sql, memeDtoMapper, userId, userId);
    }

    // buat di frontend nampilih logo "bookmark" nyala ato mati
    @Override
    public boolean isSaved(Integer userId, Integer memeId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM saved_memes WHERE user_id = ? AND meme_id = ?", Integer.class, userId, memeId);
        return count != null && count > 0;
    }

    @Override
    @Transactional
    public boolean toggleUpvote(Integer userId, Integer memeId) {
        if (hasUserVoted(userId, memeId)) {
            // kalo udah pernah upvote meme hapus
            jdbcTemplate.update("DELETE FROM votes WHERE user_id = ? AND meme_id = ?", userId, memeId);
            // kurangin jumlah upvote di tabel memes
            jdbcTemplate.update("UPDATE memes SET upvote_count = upvote_count - 1 WHERE id = ?", memeId);
            return false; // false = statusnya unliked
        } else {
            // vote values nya 1 artinya upvote bukan downvote
            jdbcTemplate.update("INSERT INTO votes (user_id, meme_id, vote_value) VALUES (?, ?, 1)", userId, memeId);
            // tambahin jumlah upvote di table meme
            jdbcTemplate.update("UPDATE memes SET upvote_count = upvote_count + 1 WHERE id = ?", memeId);
            // true = statusnya liked
            return true;
        }
    }

    @Override
    public boolean hasUserVoted(Integer userId, Integer memeId) {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM votes WHERE user_id = ? AND meme_id = ?",
                Integer.class, userId, memeId);
        return count != null && count > 0;
    }

    @Override
    @Transactional
    public void addTagsToMeme(Integer memeId, List<String> tags) {
        if (tags == null || tags.isEmpty())
            return;

        for (String tagName : tags) {
            // dibikin lowercase biar semuanya formatnya sa,a
            tagName = tagName.trim().toLowerCase();
            if (tagName.isEmpty())
                continue;

            // cek klo udah ada ga usah ngapa ngapain, ON CONFLICT (name) DO NOTHING
            String insertTagSql = "INSERT INTO tags (name) VALUES (?) ON CONFLICT (name) DO NOTHING";
            jdbcTemplate.update(insertTagSql, tagName);

            // ambil id tag yang udah di insert barusan
            String selectTagSql = "SELECT id FROM tags WHERE name = ?";
            Integer tagId = jdbcTemplate.queryForObject(selectTagSql, Integer.class, tagName);

            // gabungin di tabel relasi many to many memetag
            if (tagId != null) {
                String insertPivotSql = "INSERT INTO meme_tags (meme_id, tag_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
                jdbcTemplate.update(insertPivotSql, memeId, tagId);
            }
        }
    }

    @Override
    public List<MemeDto> findTrendingWeekly(Integer currentUserId) {
        String sql = getBaseDtoQuery()
                + " AND m.created_at >= NOW() - INTERVAL '7 days' ORDER BY m.upvote_count DESC LIMIT 10";
        return jdbcTemplate.query(sql, memeDtoMapper, currentUserId, currentUserId);
    }

    @Override
    public List<MemeDto> findAllWithPagination(int limit, int offset) {
        // useridnya diset aja 0 biar ga eror (soalnya base querynya perlu untuk isliked
        // nya itu tapi ga penting soalnya ini buat di admin)
        String sql = getBaseDtoQuery() + " ORDER BY m.id ASC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, memeDtoMapper, 0, 0, limit, offset);
    }

    @Override
    public List<MemeDto> findByCategoryWithPagination(Integer categoryId, int limit, int offset) {
        // useridnya diset aja 0 biar ga eror (soalnya base querynya perlu untuk isliked
        // nya itu tapi ga penting soalnya ini buat di admin)
        String sql = getBaseDtoQuery() + " AND m.category_id = ? ORDER BY m.id ASC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, memeDtoMapper, 0, 0, categoryId, limit, offset);
    }

    @Override
    public int countAllMemes() {
        String sql = "SELECT COUNT(*) FROM memes WHERE is_active = TRUE";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    @Override
    public int countMemesByCategory(Integer categoryId) {
        String sql = "SELECT COUNT(*) FROM memes WHERE is_active = TRUE AND category_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, categoryId);
        return count != null ? count : 0;
    }

    @Override
    public List<MemeDto> findAllWithPagination(int limit, int offset) {
        // useridnya diset aja 0 biar ga eror (soalnya base querynya perlu untuk isliked
        // nya itu tapi ga penting soalnya ini buat di admin)
        String sql = getBaseDtoQuery() + " ORDER BY m.created_at DESC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, memeDtoMapper, 0, 0, limit, offset);
    }

    @Override
    public List<MemeDto> findByCategoryWithPagination(Integer categoryId, int limit, int offset) {
        // useridnya diset aja 0 biar ga eror (soalnya base querynya perlu untuk isliked
        // nya itu tapi ga penting soalnya ini buat di admin)
        String sql = getBaseDtoQuery() + " AND m.category_id = ? ORDER BY m.created_at DESC LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, memeDtoMapper, 0, 0, categoryId, limit, offset);
    }

    @Override
    public int countAllMemes() {
        String sql = "SELECT COUNT(*) FROM memes WHERE is_active = TRUE";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    @Override
    public int countMemesByCategory(Integer categoryId) {
        String sql = "SELECT COUNT(*) FROM memes WHERE is_active = TRUE AND category_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, categoryId);
        return count != null ? count : 0;
    }

    @Override
    public List<MemeDto> findTop10ByUpvoteCount() {
        final String sql = """
                    SELECT
                        m.id, m.user_id, m.title, m.caption, m.file_url, m.media_type, m.content_type, m.created_at, m.is_locked AS locked,
                        u.username, u.profile_pic as profile_pic,
                        c.name as category_name,
                        -- hitung total upvote (pake tabel 'votes' dan filter vote_value = 1)
                        (SELECT COUNT(*) FROM votes v WHERE v.meme_id = m.id AND v.vote_value = 1) AS upvote_count,
                        -- hitung total komen
                        (SELECT COUNT(*) FROM comments cm WHERE cm.meme_id = m.id) AS comment_count,
                        -- Status default untuk laporan
                        FALSE AS liked_by_current_user,
                        FALSE AS saved_by_current_user,
                        -- Aggregasi tags menjadi JSON Array
                        (
                            SELECT COALESCE(json_agg(t.name), '[]')
                            FROM meme_tags mt
                            JOIN tags t ON mt.tag_id = t.id
                            WHERE mt.meme_id = m.id
                        ) AS tags_json
                    FROM
                        memes m
                    LEFT JOIN users u ON m.user_id = u.id
                    LEFT JOIN categories c ON m.category_id = c.id
                    WHERE
                        m.is_active = TRUE
                    ORDER BY
                        upvote_count DESC
                    LIMIT 10
                """;

        return jdbcTemplate.query(sql, memeDtoRowMapper);
    }
}