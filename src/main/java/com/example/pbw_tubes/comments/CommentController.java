package com.example.pbw_tubes.comments;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.pbw_tubes.dto.CommentDto;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
    @Autowired
    private CommentService commentService;

    // tampilin komen yg diurutkan bedasarkan waktu komen, yang paling lama di
    // paling bawah
    @GetMapping("/meme/{memeId}")
    public List<CommentDto> getComments(
            @PathVariable Integer memeId,
            @RequestParam(defaultValue = "0") Integer userId) {
        return commentService.getComments(memeId, userId);
    }

    // tampilin komen yg diurutkan bedasarkan top upvotes komen tsb
    @GetMapping("/meme/{memeId}/top")
    public List<CommentDto> getTopComments(
            @PathVariable Integer memeId,
            @RequestParam(defaultValue = "0") Integer userId) {
        return commentService.getTopCommentsByMeme(memeId, userId);
    }

    // buat add add komen
    @PostMapping(consumes = { "multipart/form-data" })
    public ResponseEntity<?> addComment(
            @RequestParam Integer userId,
            @RequestParam Integer memeId,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) MultipartFile file) {
        try {
            // logika naroh file ada di services
            Comment saved = commentService.addComment(userId, memeId, content, file);
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/upvote")
    public ResponseEntity<?> toggleUpvote(@PathVariable Integer id, @RequestParam Integer userId) {
        // kalo udah pernah upvote maka tar unvote
        boolean isLiked = commentService.toggleUpvote(userId, id);
        return ResponseEntity.ok(Map.of("success", true, "liked", isLiked));
    }

    // buat bantu front end liatin apakah user pernah upvote komen apa blm
    @GetMapping("/{id}/hasVoted")
    public Boolean hasUserVoted(@PathVariable Integer id, @RequestParam Integer userId) {
        return commentService.hasUserVoted(userId, id);
    }

    // hapus komen hanya boleh admin atau user yang komen tsb (diatur di service)
    @DeleteMapping("/{id}")
    public String deleteComment(
            @PathVariable Integer id,
            @RequestParam Integer requesterId, // user yg sedang login dan mengajukan untuk hapus komen
            @RequestParam(defaultValue = "MEMBER") String role) { // role : admin/user biasa
        try {
            return commentService.deleteComment(id, requesterId, role);
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }
}
