package com.example.pbw_tubes.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcUserRepository implements UserRepository {
  @Autowired
  JdbcTemplate jdbcTemplate;

  // query dml
  // buat nambahin user ke db aka register
  public void addUser(User user) throws Exception {
    // pake ??:user_role soalnya postgre rewel soal enum
    String query = "INSERT INTO users (username, email, password_hash, full_name, role, is_active, profile_pic) VALUES(?,?,?,?,?::user_role,?,?)";

    jdbcTemplate.update(query,
        user.getUsername(),
        user.getEmail(),
        user.getPassword(),
        user.getFull_name(),
        user.getRole(),
        user.is_active(),
        user.getProfilePic());
  }

  // sebenernya untuk update user, tapi belum tau apa aja yang bsia di update jadi
  // blm ada isinya
  public void updateUser(User user) throws Exception {

  }

  // menonaktifkan user
  public void disableUser(User user) throws Exception {
    String query = "UPDATE users SET is_active = FALSE WHERE username = ?";
    jdbcTemplate.update(query, user.getUsername());
  }

  // mengaktifkan user
  public void enableUser(User user) throws Exception {
    String query = "UPDATE users SET is_active = TRUE WHERE username = ?";
    jdbcTemplate.update(query, user.getUsername());
  }

  // query dql (select select)
  // ngambil semua user yang ada di db
  public List<User> getAllUser() {
    String query = "SELECT username, email, password_hash, role, full_name FROM users";

    return jdbcTemplate.query(query, this::mapRowToUser);
  }

  // ngambil user berdasarkan username doang, pake optional karena mungkin aja ga
  // ada user dengan username tsb
  public Optional<User> getUserByUsername(String username) {
    String sql = "SELECT * FROM users WHERE username = ?";
    List<User> results = jdbcTemplate.query(sql, this::mapRowToUser, username);
    return results.size() == 0 ? Optional.empty() : Optional.of(results.get(0));
  }

  public Optional<User> getUserByEmail(String email) {
    String sql = "SELECT * FROM users WHERE email = ? AND is_active = TRUE";
    List<User> results = jdbcTemplate.query(sql, this::mapRowToUser, email);
    return results.size() == 0 ? Optional.empty() : Optional.of(results.get(0));
  }

  // mapping dari row hasil query ke objek user, bisa ganti ganti pemakaian, nanti
  // dipakenya di yang atas itu kyk jdbcTemplate.query (sql, this::)
  public User mapRowToUser(ResultSet resultSet, int rowNum) throws SQLException {
    return new User(
        resultSet.getInt("id"),
        resultSet.getString("username"),
        resultSet.getString("email"),
        resultSet.getString("password_hash"),
        resultSet.getString("password_hash"),
        resultSet.getString("role"),
        resultSet.getString("full_name"),
        resultSet.getBoolean("is_active"),
        resultSet.getString("profile_pic"));
  }
}
