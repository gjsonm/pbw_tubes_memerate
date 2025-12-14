package com.example.pbw_tubes;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.pbw_tubes.aspect.RequiredRole;
import com.example.pbw_tubes.categories.Category;
import com.example.pbw_tubes.categories.CategoryController;
import com.example.pbw_tubes.comments.CommentService;
import com.example.pbw_tubes.dto.CommentDto;
import com.example.pbw_tubes.dto.MemeDto;
import com.example.pbw_tubes.memes.Meme;
import com.example.pbw_tubes.memes.MemeService;
import com.example.pbw_tubes.user.User;
import com.example.pbw_tubes.user.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class PageController {

  @Autowired
  MemeService memeService;

  @Autowired
  CommentService commentService;

  @Autowired
  UserService userService;

  @Autowired
  CategoryController categoryController;

  @RequiredRole("*")
  @GetMapping({ "/", "" })
  public String index(HttpSession session, Model model) {
    List<MemeDto> trendweekly = memeService.getTrendingWeekly(1);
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
    model.addAttribute("full_name", session.getAttribute("full_name"));
    model.addAttribute("profile_pic", session.getAttribute("profile_pic"));
    model.addAttribute("role", session.getAttribute("role"));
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
    model.addAttribute("full_name", session.getAttribute("full_name"));
    model.addAttribute("profile_pic", session.getAttribute("profile_pic"));
    model.addAttribute("role", session.getAttribute("role"));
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
    model.addAttribute("full_name", session.getAttribute("full_name"));
    model.addAttribute("profile_pic", session.getAttribute("profile_pic"));
    model.addAttribute("role", session.getAttribute("role"));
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
  public String report(HttpSession session, Model model) {
    if (session.getAttribute("email") == null)
      return "redirect:/login";
    List<MemeDto> trendweekly = memeService.getFeed(1, null);
    model.addAttribute("trendweekly", trendweekly);
    return "ReportAdmin";
  }

  @RequiredRole("MODERATOR")
  @GetMapping("/usermanagement")
  public String userManagement(HttpSession session, Model model) {
    if (session.getAttribute("email") == null)
      return "redirect:/login";

    List<User> userlist = userService.getAllUser();
    model.addAttribute("userlist", userlist);

    return "UserManagement";
  }

  @RequiredRole("MODERATOR")
  @GetMapping({ "/mememanagement", "/mememanagement/" })
  public String memeManagement(HttpSession session, Model model, @RequestParam(required = false) Integer categoryId,
      @RequestParam(required = false, defaultValue = "1") int page) {
    if (session.getAttribute("email") == null)
      return "redirect:/login";

    List<MemeDto> memelist;
    List<Category> categories = categoryController.getAllCategories();
    int limit = 3;
    int offset = (page - 1) * limit;

    int rowCount = memeService.countMemes(categoryId);
    int pageCount = (int) Math.ceil((double) rowCount / limit);

    memelist = memeService.getMemeWithPagination(categoryId, limit, offset);

    model.addAttribute("memelist", memelist);
    model.addAttribute("categories", categories);
    model.addAttribute("categoryId", categoryId);
    model.addAttribute("pageCount", pageCount);
    model.addAttribute("currentPage", page);
    return "MemeManagement";
  }
}
