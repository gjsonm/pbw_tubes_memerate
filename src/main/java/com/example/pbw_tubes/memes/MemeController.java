package com.example.pbw_tubes.memes;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/memes")
public class MemeController {

    @Autowired
    private MemeService memeService;

    // homepage
    @GetMapping
    public List<Meme> getAllMemes() {
        return memeService.getAllMemes();
    }

    // trending untuk public (guess bisa akses, blm final ini)
    @GetMapping("/trending")
    public List<Meme> getTrendingMemes() {
        return memeService.getTrendingMemes();
    }

    // ini buat show meme by id
    @GetMapping("/{id}")
    public Meme getMemeById(@PathVariable Integer id) {
        return memeService.getMemeById(id);
    }

    // upload meme
    @PostMapping(consumes = { "multipart/form-data" })
    public Meme uploadMeme(
            @RequestParam("title") String title,
            @RequestParam("caption") String caption,
            @RequestParam("userId") Integer userId,
            @RequestParam("file") MultipartFile file) {

        // logika upload meme diatur di service soalnya berhubungan sama file gituan
        return memeService.uploadMeme(title, caption, userId, file);
    }

    // kalo meme udah dihaous di db maka mapping nya juga dihapus
    @DeleteMapping("/{id}")
    public String deleteMeme(@PathVariable Integer id) {
        memeService.deleteMeme(id);
        return "Meme berhasil dihapus.";
    }

    // tar kurang lebih urlnya bakal jadi kek
    // localhost:8080/api/memes/search?q=kucing
    @GetMapping("/search")
    public List<Meme> searchMemes(@RequestParam("q") String keyword) {
        return memeService.searchMemes(keyword);
    }

    // ambil semua yang udah penrah disave user
    @GetMapping("/saved")
    public List<Meme> getSavedMemes(@RequestParam Integer userId) {
        return memeService.getSavedMemes(userId);
    }

    // buat toggle save , klo blm ya save kalo udah ya unsave
    @PostMapping("/{id}/save")
    public ResponseEntity<?> toggleSaveMeme(@PathVariable Integer id, @RequestParam Integer userId) {
        memeService.toggleSaveMeme(userId, id);
        boolean isNowSaved = memeService.isMemeSaved(userId, id);

        return ResponseEntity.ok().body(Map.of(
                "success", true,
                "isSaved", isNowSaved,
                "message", isNowSaved ? "Meme berhasil disimpan!" : "Meme dihapus dari simpanan."));
    }

    // cek apakah si user udah pernah saved meme ini belom
    @GetMapping("/{id}/isSaved")
    public boolean checkIsSaved(@PathVariable Integer id, @RequestParam Integer userId) {
        return memeService.isMemeSaved(userId, id);
    }
    
    //api buat buat upvoting 
    @PostMapping("/{id}/upvote")
    public ResponseEntity<?> toggleUpvote(@PathVariable Integer id, @RequestParam Integer userId) {
        boolean isLiked = memeService.toggleUpvote(userId, id);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "liked", isLiked,
                "message", isLiked ? "Meme Liked" : "Meme Unliked"));
    }

    //api buat cek apakah user udh like blm
    @GetMapping("/{id}/hasVoted")
    public boolean hasUserVoted(@PathVariable Integer id, @RequestParam Integer userId) {
        return memeService.hasUserVoted(userId, id);
    }

}
