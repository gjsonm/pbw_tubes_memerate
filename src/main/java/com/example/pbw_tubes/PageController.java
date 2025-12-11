package com.example.pbw_tubes;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.pbw_tubes.aspect.RequiredRole;

@Controller
public class PageController {

  @RequiredRole("*")
  @GetMapping({ "/", "" })
  public String index() {
    return "redirect:/homepage";
  }

  @RequiredRole("*")
  @GetMapping({ "/homepage" })
  public String homepage() {
    return "/home/homepage";
  }

  @RequiredRole("*")
  @GetMapping({ "/explore" })
  public String explore() {
    return "/explore";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/profile")
  public String profile() {
    return "profile";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/setting")
  public String setting() {
    return "settings";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/leaderboard")
  public String leaderboard() {
    return "leaderboard";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/notifikasi")
  public String notifikasi() {
    return "notifikasi";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/create")
  public String create() {
    return "create";
  }

  @RequiredRole("MODERATOR")
  @GetMapping("/report")
  public String report() {
    return "report";
  }

  @RequiredRole("MODERATOR")
  @GetMapping("/usermanagement")
  public String userManagement() {
    return "userManagement";
  }
}
