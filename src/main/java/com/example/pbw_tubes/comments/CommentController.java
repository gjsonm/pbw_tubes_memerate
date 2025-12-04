package com.example.pbw_tubes.comments;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/memes")
public class CommentController {
    @Autowired
    private CommentRepository commentRepository;

    @GetMapping("/meme/{memeId}")
    public ResponseEntity<List<Comment>> getCommentsByMeme(@PathVariable Integer memeId) {
        List<Comment> comments = commentRepository.findByMemeId(memeId);
        return ResponseEntity.ok(comments);
    }

    @PostMapping(consumes = { "multipart/form-data" })
    public ResponseEntity<?> addComment(
            @RequestParam("userId") Integer userId,
            @RequestParam("memeId") Integer memeId,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "file", required = false) MultipartFile file) {

        try {
            if ((content == null || content.trim().isEmpty()) && (file == null || file.isEmpty())) {
                return ResponseEntity.badRequest().body("Komentar harus memiliki teks atau media!");
            }

            Comment newComment = new Comment();
            newComment.setUserId(userId);
            newComment.setMemeId(memeId);
            newComment.setContent(content);
            newComment.setActive(true);

            // Simulasi upload file
            if (file != null && !file.isEmpty()) {
                newComment.setMediaFilePath("/uploads/comments/dummy.gif");
                newComment.setMediaFileUrl("http://localhost:8080/uploads/comments/dummy.gif");
                String mime = file.getContentType();
                if (mime != null && mime.startsWith("image/gif")) {
                    newComment.setMediaType(Comment.CommentMediaType.GIF);
                } else {
                    newComment.setMediaType(Comment.CommentMediaType.IMAGE);
                }
            }

            Comment savedComment = commentRepository.save(newComment);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedComment);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Gagal mengirim komentar: " + e.getMessage());
        }
    }

    // UPDATED: Menerima userId untuk validasi one-vote-per-user
    @PostMapping("/{id}/upvote")
    public ResponseEntity<?> upvoteComment(
            @PathVariable Integer id,
            @RequestParam Integer userId) { // Harus kirim userId (misal dari session/token)

        boolean success = commentRepository.addUpvote(userId, id);

        if (success) {
            return ResponseEntity.ok("Upvoted successfully");
        } else {
            return ResponseEntity.status(HttpStatus.CONFLICT) // 409 Conflict
                    .body("Anda sudah memberikan like pada komentar ini.");
        }
    }

    // Endpoint tambahan untuk UI mengecek status like user
    @GetMapping("/{id}/hasVoted")
    public ResponseEntity<Boolean> hasUserVoted(@PathVariable Integer id, @RequestParam Integer userId) {
        return ResponseEntity.ok(commentRepository.hasUserVoted(userId, id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Integer id) {
        int result = commentRepository.delete(id);
        if (result > 0) {
            return ResponseEntity.ok("Komentar berhasil dihapus");
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
