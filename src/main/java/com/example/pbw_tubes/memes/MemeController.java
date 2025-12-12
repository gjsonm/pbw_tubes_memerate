package com.example.pbw_tubes.memes;

import com.example.pbw_tubes.dto.MemeDto;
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

    // URL: /api/memes?userId=1&category=Funny
    // homepage
    @GetMapping
    public List<MemeDto> getFeed(
            @RequestParam(defaultValue = "0") Integer userId,
            @RequestParam(required = false) String category) {
        return memeService.getFeed(userId, category);
    }

    // trending untuk public (guess bisa akses, blm final ini)
    @GetMapping("/trending")
    public List<MemeDto> getTrending(@RequestParam(defaultValue = "0") Integer userId) {
        return memeService.getTrending(userId);
    }

    @GetMapping("/random")
    public List<MemeDto> getRandom(@RequestParam(defaultValue = "0") Integer userId,
            @RequestParam(defaultValue = "20") int limit) {
        return memeService.getRandom(userId, limit);
    }

    // ini buat show meme by id
    @GetMapping("/{id}")
    public ResponseEntity<MemeDto> getMemeDetail(
            @PathVariable Integer id,
            @RequestParam(defaultValue = "0") Integer userId) {
        try {
            return ResponseEntity.ok(memeService.getMemeDetail(id, userId));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // tar kurang lebih urlnya bakal jadi kek
    // localhost:8080/api/memes/search?q=kucing
    @GetMapping("/search")
    public List<MemeDto> search(
            @RequestParam("q") String keyword,
            @RequestParam(defaultValue = "0") Integer userId) {
        return memeService.searchMemes(keyword, userId);
    }

    // upload meme
    @PostMapping(consumes = { "multipart/form-data" })
    public ResponseEntity<?> uploadMeme(
            @RequestParam String title,
            @RequestParam(required = false) String caption,
            @RequestParam Integer userId,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) List<String> tags,
            @RequestParam MultipartFile file) {
        try {
            // logika upload meme diatur di service soalnya berhubungan sama file gituan
            Meme savedMeme = memeService.uploadMeme(title, caption, userId, categoryId, tags, file);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedMeme);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // kalo meme udah dihaous di db maka mapping nya juga dihapus
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMeme(@PathVariable Integer id) {
        memeService.deleteMeme(id);
        return ResponseEntity.ok("Meme berhasil dihapus.");
    }

    // api buat buat upvoting
    @PostMapping("/{id}/upvote")
    public ResponseEntity<?> toggleUpvote(@PathVariable Integer id, @RequestParam Integer userId) {
        boolean isLiked = memeService.toggleUpvote(userId, id);
        return ResponseEntity.ok(Map.of("success", true, "liked", isLiked));
    }

    // api buat cek apakah user udh like blm
    @GetMapping("/{id}/hasVoted")
    public boolean hasVoted(@PathVariable Integer id, @RequestParam Integer userId) {
        return memeService.hasUserVoted(userId, id);
    }

    // buat toggle save , klo blm ya save kalo udah ya unsave
    @PostMapping("/{id}/save")
    public ResponseEntity<?> toggleSave(@PathVariable Integer id, @RequestParam Integer userId) {
        memeService.toggleSaveMeme(userId, id);
        boolean isNowSaved = memeService.isMemeSaved(userId, id);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "isSaved", isNowSaved,
                "message", isNowSaved ? "Meme berhasil disimpan!" : "Meme dihapus dari simpanan."));
    }

    // cek apakah si user udah pernah saved meme ini belom
    @GetMapping("/{id}/isSaved")
    public boolean isSaved(@PathVariable Integer id, @RequestParam Integer userId) {
        return memeService.isMemeSaved(userId, id);
    }

    // ambil semua yang udah penrah disave user
    @GetMapping("/saved")
    public List<MemeDto> getSavedList(@RequestParam Integer userId) {
        return memeService.getSavedMemes(userId);
    }
}