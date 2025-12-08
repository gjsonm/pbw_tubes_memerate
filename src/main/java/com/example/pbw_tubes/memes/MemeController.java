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
    private MemeRepository memeRepository;

    //homepage
    @GetMapping("/") 
    public List<Meme> getAllMemes() {
        return memeRepository.findAll();
    }
  }

    //trending untuk public (guess bisa akses, blm final ini)
    @GetMapping("/trending")
    public List<Meme> getTrendingMemes() {
        return memeRepository.findTop10Trending();
    }

    // ini buat show meme by id (blm fix juga )
    @GetMapping("/{id}")
    public ResponseEntity<Meme> getMemeById(@PathVariable Long id) {
        return memeRepository.findById(id)
                .map(meme -> ResponseEntity.ok().body(meme))
                .orElse(ResponseEntity.notFound().build());
    }

    //buat logika simpen file nanti keknya harus di service biar ga kecampur campur ini cuma contoh dulu 
    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<?> uploadMeme(
            @RequestParam("title") String title,
            @RequestParam("caption") String caption,
            @RequestParam("file") MultipartFile file) {
        
        try {
            // TODO: 
            // save file di folder 'uploads/'
            // ambil path, url, content_type, size dari file yg diuplod tsb
            // bikin object Meme 
            
            // mockup dulu aja blm fix
            Meme newMeme = new Meme();
            newMeme.setTitle(title);
            newMeme.setCaption(caption);
            newMeme.setUserId(1); 
            newMeme.setMediaType(Meme.MediaType.IMAGE); 
            newMeme.setFilePath("/uploads/dummy.jpg");
            newMeme.setFileUrl("http://localhost:8080/uploads/dummy.jpg");
            newMeme.setContentType(file.getContentType());
            newMeme.setFileSize(file.getSize());

            Meme savedMeme = memeRepository.save(newMeme);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedMeme);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body("Gagal upload: " + e.getMessage());
        }
    }

    // kalo meme udah dihaous di db maka mapping nya juga dihapus
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMeme(@PathVariable Long id) {
        int result = memeRepository.delete(id);
        if (result > 0) {
            return ResponseEntity.ok().body("Meme berhasil dihapus");
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
