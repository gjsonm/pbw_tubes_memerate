package com.example.pbw_tubes.memes;

import com.example.pbw_tubes.dto.MemeDto;

import jakarta.servlet.http.HttpSession;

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

    // URL: /api/memes?userId=1&category=Funny
    // homepage
    @GetMapping
    public List<MemeDto> getFeed(
            @RequestParam(required = false) String category,
            HttpSession session) {
        Integer userId = getUserIdFromSession(session);
        return memeService.getFeed(userId, category);
    }

    // trending untuk public (guess bisa akses, blm final ini)
    @GetMapping("/trending")
    public List<MemeDto> getTrending(HttpSession session) {
        Integer userId = getUserIdFromSession(session);
        return memeService.getTrending(userId);
    }

    @GetMapping("/random")
    public List<MemeDto> getRandom(@RequestParam(defaultValue = "100") int limit, HttpSession session) {
        Integer userId = getUserIdFromSession(session);
        return memeService.getRandom(userId, limit);
    }

    // ini buat show meme by id
    @GetMapping("/{id}")
    public ResponseEntity<MemeDto> getMemeDetail(@PathVariable Integer id, HttpSession session) {
        try {
            Integer userId = getUserIdFromSession(session);
            return ResponseEntity.ok(memeService.getMemeDetail(id, userId));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // tar kurang lebih urlnya bakal jadi kek
    // localhost:8080/api/memes/search?q=kucing
    @GetMapping("/search")
    public List<MemeDto> search(@RequestParam("q") String keyword, HttpSession session) {
        Integer userId = getUserIdFromSession(session);
        return memeService.searchMemes(keyword, userId);
    }

    // upload meme
    @PostMapping(consumes = { "multipart/form-data" })
    public ResponseEntity<?> uploadMeme(
            @RequestParam String title,
            @RequestParam(required = false) String caption,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) List<String> tags,
            @RequestParam MultipartFile file,
            HttpSession session) {
        try {
            Integer userId = getUserIdRequired(session);
            // logika upload meme diatur di service soalnya berhubungan sama file gituan
            Meme savedMeme = memeService.uploadMeme(title, caption, userId, categoryId, tags, file);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedMeme);
        } catch (RuntimeException e) {
            if (e.getMessage().startsWith("Unauthorized"))
                return ResponseEntity.status(401).body(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // kalo meme udah dihaous di db maka mapping nya juga dihapus
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMeme(@PathVariable Integer id, HttpSession session) {
        try {
            // ambil id sama role dari user yg sdg login
            Integer requesterId = getUserIdRequired(session);
            String role = (String) session.getAttribute("role");
            if (role == null)
                role = "MEMBER";

            memeService.deleteMeme(id, requesterId, role);

            return ResponseEntity.ok("Meme berhasil dihapus.");
        } catch (RuntimeException e) {
            if (e.getMessage().startsWith("Unauthorized")) {
                return ResponseEntity.status(401).body(e.getMessage());
            } else if (e.getMessage().startsWith("Akses Ditolak")) {
                return ResponseEntity.status(403).body(e.getMessage());
            }
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    // api buat buat upvoting
    @PostMapping("/{id}/upvote")
    public ResponseEntity<?> toggleUpvote(@PathVariable Integer id, HttpSession session) {
        try {
            Integer userId = getUserIdRequired(session);
            boolean isLiked = memeService.toggleUpvote(userId, id);
            return ResponseEntity.ok(Map.of("success", true, "liked", isLiked));
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Login required"));
        }
    }

    // api buat cek apakah user udh like blm
    @GetMapping("/{id}/hasVoted")
    public boolean hasVoted(@PathVariable Integer id, HttpSession session) {
        Integer userId = getUserIdFromSession(session);
        return memeService.hasUserVoted(userId, id);
    }

    // buat toggle save , klo blm ya save kalo udah ya unsave
    @PostMapping("/{id}/save")
    public ResponseEntity<?> toggleSave(@PathVariable Integer id, HttpSession session) {
        try {
            Integer userId = getUserIdRequired(session);
            memeService.toggleSaveMeme(userId, id);
            boolean isNowSaved = memeService.isMemeSaved(userId, id);
            return ResponseEntity.ok(Map.of("success", true, "isSaved", isNowSaved));
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Login required"));
        }
    }

    // cek apakah si user udah pernah saved meme ini belom
    @GetMapping("/{id}/isSaved")
    public boolean isSaved(@PathVariable Integer id, HttpSession session) {
        Integer userId = getUserIdFromSession(session);
        return memeService.isMemeSaved(userId, id);
    }

    // ambil semua yang udah penrah disave user
    @GetMapping("/saved")
    public ResponseEntity<?> getSavedList(HttpSession session) {
        try {
            Integer userId = getUserIdRequired(session);
            return ResponseEntity.ok(memeService.getSavedMemes(userId));
        } catch (RuntimeException e) { // harusnya udah ditanganin sama page controller tapi jaga jaga aja biar ga
                                       // kebobolan (kemaren kebobolan gatau kenapa)
            return ResponseEntity.status(401).body("Silakan login untuk melihat simpanan.");
        }
    }

    //api untuk lock kolom komentar
    @PostMapping("/{id}/lock")
    public ResponseEntity<?> lockComments(
            @PathVariable Integer id,
            @RequestParam boolean locked, // true = locked, false = unlocked
            HttpSession session) {
        try {
            Integer userId = getUserIdRequired(session);

            String role = (String) session.getAttribute("role");
            if (role == null)
                role = "MEMBER";
            //cek yg mau lock komen itu pemilik / admin ada di service
            memeService.setLockStatus(id, userId, role, locked);

            String msg = locked ? "Komentar dinonaktifkan." : "Komentar diaktifkan kembali.";
            return ResponseEntity.ok(Map.of("success", true, "message", msg));

        } catch (RuntimeException e) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}