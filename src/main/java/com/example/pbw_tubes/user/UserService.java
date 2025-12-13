package com.example.pbw_tubes.user;

import java.util.List;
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

  // method untuk login, passwordnya di encode dulu baru dimasukkin ke db
  public boolean register(User user) throws Exception {
    user.setRole("MEMBER");
    user.set_active(true);
    user.setPassword(passwordEncoder.encode(user.getPassword()));
    userRepository.addUser(user);
    return true;
  }

  // service buat user login, kalo misal ketemu username nya di db, cek password,
  // kalo salah return null;
  public User login(String email, String password) {
    Optional<User> mail = userRepository.getUserByEmail(email);
    if (mail.isPresent()) {
      User user = mail.get();

      if (passwordEncoder.matches(password, user.getPassword())) {
        return user;
      } else {
        return null;
      }
    } else {
      return null;
    }
  }

  public List<User> getAllUser() {
    return userRepository.getAllUser();
  }

  public void deleteUser(Integer userId) {
    userRepository.disableUser(userId);
  }
}
