package com.example.pbw_tubes;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.pbw_tubes.aspect.RequiredRole;
import com.example.pbw_tubes.memes.Meme;
import com.example.pbw_tubes.memes.MemeService;

import jakarta.servlet.http.HttpSession;

@Controller
public class PageController {

  @Autowired
  MemeService memeService;

  @RequiredRole("*")
  @GetMapping({ "/", "" })
  public String index() {
    return "/home/Homepage";
  }

  @RequiredRole("*")
  @GetMapping({ "/explore" })
  public String explore() {
    return "Explore";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/profile")
  public String profile(Model model, HttpSession session) {
    List<Meme> memelist = memeService.getMemeForUser((int) session.getAttribute("id"));
    model.addAttribute("username", session.getAttribute("username"));
    model.addAttribute("post_count", memeService.getMemeForUser((int) session.getAttribute("id")).size());
    model.addAttribute("memelist", memelist);
    return "Profile";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/setting")
  public String setting() {
    return "Settings";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/leaderboard")
  public String leaderboard() {
    return "Leaderboard";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/notifikasi")
  public String notifikasi() {
    return "Notifikasi";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/create")
  public String create() {
    return "Create";
  }

  @RequiredRole("MODERATOR")
  @GetMapping("/report")
  public String report() {
    return "ReportAdmin";
  }

  @RequiredRole("MODERATOR")
  @GetMapping("/usermanagement")
  public String userManagement() {
    return "userManagement";
  }
}
