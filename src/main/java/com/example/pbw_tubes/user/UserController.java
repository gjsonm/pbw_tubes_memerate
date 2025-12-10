package com.example.pbw_tubes.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.graphql.GraphQlProperties.Http;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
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
    if (session.getAttribute("username") != null)
      return "redirect:/";
    return "register";
  }

  @PostMapping("/register")
  public String register(@Valid User user, BindingResult bindingResult) throws Exception {
    if (!user.getPassword().equals(user.getConfirmPassword())) {
      bindingResult.rejectValue("confirmPassword", "PasswordMismatch", "Password do not match");
    }

    if (bindingResult.hasErrors()) {
      return "register";
    }

    try {
      userService.register(user);
    } catch (Exception e) {
      bindingResult.rejectValue("username", "duplicate.username", "Username already exist!");
      return "register";
    }

    return "redirect:/";
  }
}
