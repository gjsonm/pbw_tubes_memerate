package com.example.pbw_tubes;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.pbw_tubes.user.User;
import com.example.pbw_tubes.user.UserService;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
public class LoginController {

  @Autowired
  UserService userService;

  // return login page kalo belom login, kalo udah return ke index
  @GetMapping("/login")
  public String getLogin(HttpSession session) {
    if (session.getAttribute("email") != null)
      return "redirect:/";
    return "Login";
  }

  // post mapping buat ketika orang lagi mau login, login pake email dan
  // password, terus bikin session
  @PostMapping("/login")
  public String login(@RequestParam String email, @RequestParam String password, Model model,
      HttpSession session) {
    User user = userService.login(email, password);

    if (user == null) {
      // ini kalo misal ga ketemu user yang ini mau login atau salah password,
      // statusnya failed bakal ada kyk username or password failed dlsb
      model.addAttribute("status", "failed");
      return "Login";
    } else {

      // ini apa aja yang di set ke session, id, username, role, email, fullname
      session.setAttribute("id", user.getId());
      session.setAttribute("username", user.getUsername());
      session.setAttribute("email", email);
      session.setAttribute("role", user.getRole());
      session.setAttribute("full_name", user.getFull_name());
      session.setAttribute("profile_pic", user.getProfilePic());
      System.out.println(user.getProfilePic());
      return "redirect:/";
    }
  }

  @GetMapping("/forget")
  public String forgotPassView() {
    return "forget";
  }

  @PostMapping("/forget")
  public String forgetPassSubmitFOrm(@RequestBody String email, Model model) {
    // TODO: logika forget passnya gmn
    model.addAttribute("message", "Kode OTP dikirimkan melalui emailmu wkwkkw");
    return "forget";
  }

  // kalo logout ke redirect ke homepage(index for now)
  @GetMapping("/logout")
  public String logout(HttpSession session) {
    session.invalidate();
    return "redirect:/";
  }
}
