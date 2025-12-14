package com.example.pbw_tubes.comments;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.pbw_tubes.dto.CommentDto;

import jakarta.servlet.http.HttpSession;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
    @Autowired
    private CommentService commentService;

    // karena guess bisa liat bbrp halaman, nah biar pas halamann ada yg perlu
    // session gitu biar kita ga usah selalu liat apakah ada session jadi tinggal
    // panggil method ini
    private Integer getUserIdFromSession(HttpSession session) {
        if (session == null || session.getAttribute("id") == null) {
            return 0; // 0 == blm login atoga guess
        }
        return (Integer) session.getAttribute("id");
    }

    // ini kalo misalnya buat nentuin apakah user teh member atau guess (biar ga
    // bisa upload)
    private Integer getUserIdRequired(HttpSession session) {
        Integer id = getUserIdFromSession(session);
        if (id == 0) {
            throw new RuntimeException("Unauthorized: Silakan login terlebih dahulu.");
        }
        return id;
    }

    // tampilin komen yg diurutkan bedasarkan waktu komen, yang paling lama di
    // paling bawah
    @GetMapping("/meme/{memeId}")
    public List<CommentDto> getComments(@PathVariable Integer memeId, HttpSession session) {
        Integer userId = getUserIdFromSession(session);
        return commentService.getComments(memeId, userId);
    }

    // tampilin komen yg diurutkan bedasarkan top upvotes komen tsb
    @GetMapping("/meme/{memeId}/top")
    public List<CommentDto> getTopComments(@PathVariable Integer memeId, HttpSession session) {
        Integer userId = getUserIdFromSession(session);
        return commentService.getTopCommentsByMeme(memeId, userId);
    }

    // buat add add komen
    @PostMapping(consumes = { "multipart/form-data" })
    public ResponseEntity<?> addComment(
            @RequestParam Integer memeId,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) MultipartFile file,
            HttpSession session) {
        try {
            Integer userId = getUserIdRequired(session);
            // logika save file ada di service
            Comment saved = commentService.addComment(userId, memeId, content, file);
            return ResponseEntity.ok(saved);
        } catch (RuntimeException e) {
            if ("Unauthorized".equals(e.getMessage()))
                return ResponseEntity.status(401).body("Login required");
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/upvote")
    public ResponseEntity<?> toggleUpvote(@PathVariable Integer id, HttpSession session) {
        try {
            Integer userId = getUserIdRequired(session);
            // kalo udah pernah upvote maka tar unvote
            boolean isLiked = commentService.toggleUpvote(userId, id);
            return ResponseEntity.ok(Map.of("success", true, "liked", isLiked));
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(Map.of("success", false));
        }
    }

    // buat bantu front end liatin apakah user pernah upvote komen apa blm
    @GetMapping("/{id}/hasVoted")
    public Boolean hasVoted(@PathVariable Integer id, HttpSession session) {
        Integer userId = getUserIdFromSession(session);
        return commentService.hasUserVoted(userId, id);
    }


    // hapus komen hanya boleh admin atau user yang komen tsb (diatur di service)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Integer id, HttpSession session) {
        try {
            Integer requesterId = getUserIdRequired(session);// user yg sedang login dan mengajukan untuk hapus komen
            // role : admin/user biasa
            String role = (String) session.getAttribute("role");
            //ini sih biar ga ngerusak db soalnya tar enumnya null
            if (role == null)
                role = "MEMBER";

            String result = commentService.deleteComment(id, requesterId, role);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(e.getMessage());
        }
    }
}
