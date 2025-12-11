package com.example.pbw_tubes;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.pbw_tubes.aspect.RequiredRole;

@Controller
public class PageController {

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
  public String profile() {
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
