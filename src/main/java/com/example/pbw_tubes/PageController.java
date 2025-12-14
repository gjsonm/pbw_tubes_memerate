package com.example.pbw_tubes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.pbw_tubes.aspect.RequiredRole;
import com.example.pbw_tubes.comments.CommentService;
import com.example.pbw_tubes.dto.CommentDto;
import com.example.pbw_tubes.dto.MemeDto;
import com.example.pbw_tubes.memes.Meme;
import com.example.pbw_tubes.memes.MemeService;

import jakarta.servlet.http.HttpSession;

@Controller
public class PageController {

  @Autowired
  MemeService memeService;

  @Autowired
  CommentService commentService;

  @RequiredRole("*")
  @GetMapping({ "/", "" })
  public String index(HttpSession session, Model model) {
    List<MemeDto> trendweekly = memeService.getTrendingWeekly();
    model.addAttribute("trendweekly", trendweekly);
    return "/home/Homepage";
  }

  @RequiredRole("*")
  @GetMapping("/explore")
  public String explore(HttpSession session) {
    if (session.getAttribute("email") == null)
      return "redirect:/login";
    return "explore";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/profile")
  public String profile(Model model, HttpSession session) {
    if (session.getAttribute("email") == null)
      return "redirect:/login";

    List<Meme> memelist = memeService.getMemeForUser((int) session.getAttribute("id"));

    // ini jadi mapping 1 1 setiap si meme ke komen, biar tinggal pake di thymeleaf
    Map<Integer, List<CommentDto>> memeCommentsMap = new HashMap<>();
    for (Meme meme : memelist) {
      List<CommentDto> comments = commentService.getTopCommentsByMeme(meme.getId(),
          (Integer) session.getAttribute("id")); // Ambil komentar berdasarkan memeId
      memeCommentsMap.put(meme.getId(), comments);
    }
    model.addAttribute("username", session.getAttribute("username"));
    model.addAttribute("post_count", memeService.getMemeForUser((int) session.getAttribute("id")).size());
    model.addAttribute("memelist", memelist);
    model.addAttribute("memecommentsmap", memeCommentsMap); // Tambahkan data komentar ke model
    model.addAttribute("activeTab", "post");

    return "Profile";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/profile/saved")
  public String profilesaved(Model model, HttpSession session) {
    if (session.getAttribute("email") == null)
      return "redirect:/login";

    List<MemeDto> memelist = memeService.getSavedMemes((int) session.getAttribute("id"));

    // ini jadi mapping 1 1 setiap si meme ke komen, biar tinggal pake di thymeleaf
    Map<Integer, List<CommentDto>> memeCommentsMap = new HashMap<>();
    for (MemeDto meme : memelist) {
      List<CommentDto> comments = commentService.getTopCommentsByMeme(meme.getId(),
          (Integer) session.getAttribute("id")); // Ambil komentar berdasarkan memeId
      memeCommentsMap.put(meme.getId(), comments);
    }
    model.addAttribute("username", session.getAttribute("username"));
    model.addAttribute("post_count", memeService.getMemeForUser((int) session.getAttribute("id")).size());
    model.addAttribute("memelist", memelist);
    model.addAttribute("memecommentsmap", memeCommentsMap); // Tambahkan data komentar ke model
    model.addAttribute("activeTab", "saved");

    return "Profile";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/profile/liked")
  public String profileliked(Model model, HttpSession session) {
    if (session.getAttribute("email") == null)
      return "redirect:/login";

    List<MemeDto> memelist = memeService.getLikedMemes((int) session.getAttribute("id"));

    // ini jadi mapping 1 1 setiap si meme ke komen, biar tinggal pake di thymeleaf
    Map<Integer, List<CommentDto>> memeCommentsMap = new HashMap<>();
    for (MemeDto meme : memelist) {
      List<CommentDto> comments = commentService.getTopCommentsByMeme(meme.getId(),
          (Integer) session.getAttribute("id")); // Ambil komentar berdasarkan memeId
      memeCommentsMap.put(meme.getId(), comments);
    }
    model.addAttribute("username", session.getAttribute("username"));
    model.addAttribute("post_count", memeService.getMemeForUser((int) session.getAttribute("id")).size());
    model.addAttribute("memelist", memelist);
    model.addAttribute("memecommentsmap", memeCommentsMap); // Tambahkan data komentar ke model
    model.addAttribute("activeTab", "liked");

    return "Profile";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/setting")
  public String setting(HttpSession session) {
    if (session.getAttribute("email") == null)
      return "redirect:/login";
    return "Settings";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/leaderboard")
  public String leaderboard(HttpSession session, Model model) {
    if (session.getAttribute("email") == null)
      return "redirect:/login";

    List<MemeDto> trendlist = memeService.getTrending((int) session.getAttribute("id"));
    model.addAttribute("username", session.getAttribute("username"));
    model.addAttribute("trendlist", trendlist);
    return "Leaderboard";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/notifikasi")
  public String notifikasi(HttpSession session) {
    if (session.getAttribute("email") == null)
      return "redirect:/login";
    return "Notifikasi";
  }

  @RequiredRole({ "MEMBER", "MODERATOR" })
  @GetMapping("/create")
  public String create(HttpSession session) {
    if (session.getAttribute("email") == null)
      return "redirect:/login";
    return "Create";
  }

  @RequiredRole("MODERATOR")
  @GetMapping("/report")
  public String report(HttpSession session) {
    if (session.getAttribute("email") == null)
      return "redirect:/login";
    return "ReportAdmin";
  }

  @RequiredRole("MODERATOR")
  @GetMapping("/usermanagement")
  public String userManagement(HttpSession session) {
    if (session.getAttribute("email") == null)
      return "redirect:/login";
    return "userManagement";
  }
}
