package com.example.pbw_tubes.memes;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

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
    //upload meme 
    @PostMapping(consumes = {"multipart/form-data"})
    public Meme uploadMeme(
            @RequestParam("title") String title,
            @RequestParam("caption") String caption,
            @RequestParam("userId") Integer userId,
            @RequestParam("file") MultipartFile file) {
        
        //logika upload meme diatur di service soalnya berhubungan sama file gituan
        return memeService.uploadMeme(title, caption, userId, file);
    }

    // kalo meme udah dihaous di db maka mapping nya juga dihapus
    @DeleteMapping("/{id}")
    public String deleteMeme(@PathVariable Integer id) {
        memeService.deleteMeme(id);
        return "Meme berhasil dihapus.";
    }
}
