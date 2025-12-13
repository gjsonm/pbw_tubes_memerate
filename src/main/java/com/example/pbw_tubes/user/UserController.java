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

import com.example.pbw_tubes.aspect.RequiredRole;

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

  @PostMapping("/register")
  public String register(@Valid User user, BindingResult bindingResult) throws Exception {
    System.out.println("INI REGISTER");
    if (!user.getPassword().equals(user.getConfirmPassword())) {
      bindingResult.rejectValue("confirmPassword", "PasswordMismatch", "Password do not match");
    }

    if (bindingResult.hasErrors()) {
      bindingResult.getFieldErrors().forEach(error -> {
        System.out.println("Field error: " + error.getField() + " - " + error.getDefaultMessage());
      });
      return "Register";
    }

    try {
      userService.register(user);
    } catch (Exception e) {
      bindingResult.getFieldErrors().forEach(error -> {
        System.out.println("Field error: " + error.getField() + " - " + error.getDefaultMessage());
      });
      bindingResult.rejectValue("username", "duplicate.username", "Username already exist!");
      return "Register";
    }

    return "redirect:/login";
  }

  @DeleteMapping("/user/{id}")
  public ResponseEntity<?> deleteUser(@PathVariable Integer id) {
    userService.deleteUser(id);
    return ResponseEntity.ok("User berhasil dinonaktifkan.");
  }
}
