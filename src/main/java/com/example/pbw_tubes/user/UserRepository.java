package com.example.pbw_tubes.user;

import java.util.ArrayList;
import java.util.Optional;

public interface UserRepository {

  // query dml
  void addUser(User user) throws Exception; // register

  void updateUser(User user) throws Exception;

  void disableUser(User user) throws Exception;

  // query dql (select select)
  ArrayList<User> getAllUser();

  Optional<User> getUserByUsername(String username);
}
