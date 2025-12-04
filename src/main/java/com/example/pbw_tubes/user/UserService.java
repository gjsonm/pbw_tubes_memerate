package com.example.pbw_tubes.user;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  public User login(String username, String password) {
    Optional<User> uname = userRepository.getUserByUsername(username);
    if (uname.isPresent()) {
      User user = uname.get();

      if (passwordEncoder.matches(password, user.getPassword())) {
        return user;
      } else {
        return null;
      }
    } else {
      return null;
    }
  }
}
