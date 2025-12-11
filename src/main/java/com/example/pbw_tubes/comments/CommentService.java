package com.example.pbw_tubes.comments;

import com.example.pbw_tubes.dto.CommentDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class CommentService {

    @Autowired
    private JdbcCommentRepository jdbcCommentRepository; 

    private final Path fileStorageLocation;

    public CommentService() {
        // kalo blm ada folder /uploads/comments buat, kalo udah ada lanjut aja
        this.fileStorageLocation = Paths.get("src/main/resources/static/uploads/comments")
                .toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Tidak bisa membuat folder upload komentar.", ex);
        }
    }

    public List<CommentDto> getComments(Integer memeId, Integer currentUserId) {
        // Panggil method baru di repo yang return DTO
        return jdbcCommentRepository.findByMemeId(memeId, currentUserId);
    }
    
    // Bisa tambahkan sort by top jika perlu
    // tampilin komen yg diurutkan bedasarkan top upvotes komen tsb
    public List<CommentDto> getTopCommentsByMeme(Integer memeId, Integer currentUserId) {
        return jdbcCommentRepository.findByMemeIdTopSorted(memeId, currentUserId);
    }

    public Comment addComment(Integer userId, Integer memeId, String content, MultipartFile file) {
        // komen harus ada isinya antara teks aja atau aset (gif/img) aja ato ada 22nya
        if ((content == null || content.trim().isEmpty()) && (file == null || file.isEmpty())) {
            throw new IllegalArgumentException("Komentar harus memiliki teks atau media!");
        }

        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setMemeId(memeId);
        comment.setContent(content);
        comment.setActive(true);

        // kalo ada asset (gif/gambar)
        if (file != null && !file.isEmpty()) {
            try {
                // file.getOriginFilename untuk ambil nama aseli file
                // object.requireNonNull( ) untuk memastikan namanya ga kosong / null, kalo null
                // return null pointer exception
                // StringUtils.cleanPath = buat keamanan, ngehapus .. dan / biar ga bisa ngacak
                // ngacak server
                String fileName = UUID.randomUUID() + "_" + StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
                // nentuin file path tujuan (relative soalnya fileStorageLocationnya juga
                // relative )
                Path targetLocation = this.fileStorageLocation.resolve(fileName);
                // copy dari input stream ke target lokasi dan replace yang udah pernah ada
                // (tapi ya keknya ga mungkin soalnya ada UUID yg buat nama unik)
                Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
                
                // TODO : PASTIIN RESOURCE HANDLER DI KONFIGURASI BIAR BISA DIAKSES BROWSER
                // save dulu path di server (lokal) dan URL publik(di object)
                comment.setMediaFilePath(targetLocation.toString());
                comment.setMediaFileUrl("/uploads/comments/" + fileName);
                
                // pilih enum media type (GIF, ato IMAE aja) pake method helper
                String mime = file.getContentType();
                if (mime != null && mime.startsWith("image/gif")) 
                    comment.setMediaType(Comment.CommentMediaType.GIF);
                else 
                    comment.setMediaType(Comment.CommentMediaType.IMAGE); // Default ke Image jika bukan Gif
                    
            } catch (IOException ex) {
                throw new RuntimeException("Gagal upload gambar komentar", ex);
            }
        }
        return jdbcCommentRepository.save(comment);
    }

    // --- ACTIONS ---
    public boolean toggleUpvote(Integer userId, Integer commentId) {
        return jdbcCommentRepository.toggleUpvote(userId, commentId);
    }
    
    public boolean hasUserVoted(Integer userId, Integer commentId) {
        return jdbcCommentRepository.hasUserVoted(userId, commentId);
    }

    public String deleteComment(Integer commentId, Integer requesterId, String role) {
       // lihat apakah benar komennya ada di db,panggil repo
       // Logic validasi owner/moderator bisa ditambahkan disini
       // Untuk simple:
       // user hanya bisa hapus komen punya dia sendiri
       // cek apakah yang ingin menghapus moderator / admint bukan
       // 4. Validasi Akhir
       jdbcCommentRepository.delete(commentId);
       return "Komentar berhasil dihapus.";
    }
}