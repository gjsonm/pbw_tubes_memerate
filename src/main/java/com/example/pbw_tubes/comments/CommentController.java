package com.example.pbw_tubes.comments;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/comments")
public class CommentController {
    @Autowired
    private CommentService commentService;

    @GetMapping
    public String index() {
        return new String("Halo, dari ini Comments");
    }
    

    // tampilin komen yg diurutkan bedasarkan waktu komen, yang paling lama di
    // paling bawah
    @GetMapping("/meme/{memeId}")
    public List<Comment> getCommentsByMeme(@PathVariable Integer memeId) {
        return commentService.getCommentsByMeme(memeId);
    }

    // tampilin komen yg diurutkan bedasarkan top upvotes komen tsb
    @GetMapping("/meme/{memeId}/top")
    public List<Comment> getTopCommentsByMeme(@PathVariable Integer memeId) {
        return commentService.getTopCommentsByMeme(memeId);
    }

    // buat add add komen
    @PostMapping(consumes = { "multipart/form-data" })
    public Comment addComment(
            @RequestParam("userId") Integer userId,
            @RequestParam("memeId") Integer memeId,
            @RequestParam(value = "content", required = false) String content,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        // logika naroh file ada di services
        return commentService.addComment(userId, memeId, content, file);
    }

    @PostMapping("/{id}/upvote")
    public String upvoteComment(@PathVariable Integer id, @RequestParam Integer userId) {
        // kalo udah pernah upvote komen sebelumnya maka gabisa upvote lagi (diatur di
        // service)
        boolean success = commentService.upvoteComment(userId, id);
        if (success) {
            return "Upvoted successfully";
        } else {
            return "Gagal: Anda sudah like komentar ini.";
        }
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
            @RequestParam Integer requesterId, //user yg sedang login dan mengajukan untuk hapus komen 
            @RequestParam String role) {  //role : admin/user biasa

        try {
            return commentService.deleteComment(id, requesterId, role);
        } catch (RuntimeException e) {
            return e.getMessage();
        }
    }
}
