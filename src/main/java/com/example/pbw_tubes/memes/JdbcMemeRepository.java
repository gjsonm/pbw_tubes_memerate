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
        meme.setId(rs.getLong("id"));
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
        
        // updated_at boleh null kalo blm diupdate 
        if (rs.getTimestamp("updated_at") != null) {
            meme.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        }
        return meme;
    };

    @Override
    public List<Meme> findAll() {
        String sql = "SELECT * FROM memes ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, memeRowMapper);
    }

    @Override
    public Optional<Meme> findById(Long id) {
        String sql = "SELECT * FROM memes WHERE id = ?";
        try {
            Meme meme = jdbcTemplate.queryForObject(sql, memeRowMapper, id);
            return Optional.ofNullable(meme);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    //kalo blom ada id insert ke db kalo ada update aja 
    @Override
    public Meme save(Meme meme) {
        if (meme.getId() == null) {
            return insert(meme);
        } else {
            return update(meme);
        }
    }

    private Meme insert(Meme meme) {
        // sintaks ?:: biar di psotgre tau itu bukan string biasa tapi enum (emang gitu sintaksnya) misal "IMAGE::media_type", bair ga error
        String sql = "INSERT INTO memes (user_id, category_id, title, caption, file_path, file_url, media_type, content_type, file_size) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?::media_type, ?, ?)";
        
        //buat ambil primary key setelah query insert tanpa perlu query select lagi 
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
            return ps;
        }, keyHolder);

        //ambil pk
        if (keyHolder.getKey() != null) {
            meme.setId(keyHolder.getKey().longValue());
        }
        return meme;
    }

    //  cuma buat update metadata meme (judul/caption/category), update file dll diatasin di service 
    private Meme update(Meme meme) {
        String sql = "UPDATE memes SET category_id=?, title=?, caption=?, updated_at=CURRENT_TIMESTAMP WHERE id=?";
        jdbcTemplate.update(sql, 
            meme.getCategoryId(), 
            meme.getTitle(), 
            meme.getCaption(), 
            meme.getId()
        );
        return meme;
    }

    @Override
    public int delete(Long id) {
        String sql = "DELETE FROM memes WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    @Override
    public List<Meme> findTop10Trending() {
        String sql = "SELECT * FROM memes ORDER BY upvote_count DESC LIMIT 10";
        return jdbcTemplate.query(sql, memeRowMapper);
    }

    @Override
    public List<Meme> findByUserId(Integer userId) {
        String sql = "SELECT * FROM memes WHERE user_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, memeRowMapper, userId);
    }
}