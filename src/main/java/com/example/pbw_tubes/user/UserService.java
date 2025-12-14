package com.example.pbw_tubes.user;

import java.util.List;
import java.io.IOException;
import java.nio.file.*;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UserService {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  private final Path profileStorageLocation;

  public UserService() {
    // path ke folder profiles
    this.profileStorageLocation = Paths.get("src/main/resources/static/uploads/profiles")
        .toAbsolutePath().normalize();
    try {
      Files.createDirectories(this.profileStorageLocation);
    } catch (Exception ex) {
      throw new RuntimeException("Gagal mendapatkan folder upload profile.", ex);
    }
  }

  // method untuk login, passwordnya di encode dulu baru dimasukkin ke db
  public boolean register(User user, MultipartFile file) throws Exception {
    user.setRole("MEMBER");
    user.set_active(true);
    user.setPassword(passwordEncoder.encode(user.getPassword()));

    // untuk nyimpen foto profile
    if (file != null && !file.isEmpty()) {
      try {
        // file.getOriginFilename untuk ambil nama aseli file
        // object.requireNonNull( ) untuk memastikan namanya ga kosong / null, kalo null
        // return null pointer exception
        // StringUtils.cleanPath = buat keamanan, ngehapus .. dan / biar ga bisa ngacak
        // ngacak server
        String originalName = StringUtils.cleanPath(file.getOriginalFilename());
        String extension = "";
        int i = originalName.lastIndexOf('.');
        if (i > 0)
          extension = originalName.substring(i);

        String fileName = UUID.randomUUID().toString() + extension;

        // nentuin file path tujuan (relative soalnya fileStorageLocationnya juga
        // relative )
        Path targetLocation = this.profileStorageLocation.resolve(fileName);
        // copy dari input stream ke target lokasi dan replace yang udah pernah ada
        // (tapi ya keknya ga mungkin soalnya ada UUID yg buat nama unik)
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        // set path ke dto user
        user.setProfilePic("/uploads/profiles/" + fileName);

      } catch (IOException ex) {
        throw new RuntimeException("Gagal menyimpan foto profil", ex);
      }
    } else {
      // default kalau malaz pake pp
      user.setProfilePic("/assets/PP.jpg");
    }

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

  public void disableUser(Integer userId) {
    userRepository.disableUser(userId);
  }

  public void enableUser(Integer userId) {
    userRepository.enableUser(userId);
  }
}
