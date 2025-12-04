package com.example.pbw_tubes.user;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JDBCUserRepository implements UserRepository {
  @Autowired
  JdbcTemplate jdbcTemplate;

  // query dml
  public void addUser(User user) throws Exception {

  } // register

  public void updateUser(User user) throws Exception {

  }

  public void disableUser(User user) throws Exception {

  }

  // query dql (select select)
  public ArrayList<User> getAllUser() {
    return null;
  }

  public Optional<User> getUserByUsername(String username) {
    return null;
  }

  public User mapRowToUser(ResultSet resultSet) {
    return null;
  }
}
