package com.example.pbw_tubes;

import org.springframework.boot.autoconfigure.graphql.GraphQlProperties.Http;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.pbw_tubes.aspect.RequiredRole;

import jakarta.servlet.http.HttpSession;

@Controller
public class PageController {

  @RequiredRole("*")
  @GetMapping({ "/", "" })
  public String index() {
    return "homepage";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/profile")
  public String profile() {
    return "profile";
  }

  @GetMapping("/setting")
  public String setting() {
    return "setting";
  }

  @GetMapping("/leaderboard")
  public String leaderboard() {
    return "leaderboard";
  }

  @GetMapping("/notifikasi")
  public String notifikasi() {
    return "notifikasi";
  }

  @GetMapping("/create")
  public String create() {
    return "create";
  }

  @GetMapping("/report")
  public String report() {
    return "report";
  }

  @GetMapping("/usermanagement")
  public String userManagement() {
    return "userManagement";
  }
}
