package com.example.pbw_tubes.user;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.autoconfigure.graphql.GraphQlProperties.Http;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class UserController {

  @Autowired
  private UserService userService;

  // ngambil page register
  @GetMapping("/register")
  public String registerView(HttpSession session, User user) {
    // kalo misal orangnya udah login, ya gabisa register harus logout dulu
    System.out.println("INI REGISTER VIEW");
    if (session.getAttribute("email") != null)
      return "redirect:/";
    return "Register";
  }

  // untuk register user yg ada foto profilenya
  @PostMapping("/register")
  public String register(@Valid User user,
      BindingResult bindingResult,
      @RequestParam("file") MultipartFile file) {

    if (user.getPassword() != null && !user.getPassword().equals(user.getConfirmPassword())) {
      bindingResult.rejectValue("confirmPassword", "PasswordMismatch", "Password do not match");
    }

    if (bindingResult.hasErrors()) {
      return "Register";
    }

    try {

      userService.register(user, file);
    } catch (Exception e) {
      e.printStackTrace();
      bindingResult.rejectValue("username", "duplicate.username",
          "Username or Email already exist ");
      return "Register";
    }

    return "redirect:/login";
  }

  @PostMapping("/user/disable/{id}")
  public ResponseEntity<?> deleteUser(@PathVariable Integer id) {
    userService.disableUser(id);
    return ResponseEntity.ok("User berhasil dinonaktifkan.");
  }

  @PostMapping("/user/enable/{id}")
  public ResponseEntity<?> enableUser(@PathVariable Integer id) {
    userService.enableUser(id);
    return ResponseEntity.ok("User berhasil dinonaktifkan.");
  }
}
