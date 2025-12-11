package com.example.pbw_tubes.comments;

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
    private CommentRepository commentRepository;
    // path untuk nyimpen asset komen gambar / gif (relative ke project ini)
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

    public List<Comment> getCommentsByMeme(Integer memeId) {
        return commentRepository.findByMemeId(memeId);
    }

    public List<Comment> getTopCommentsByMeme(Integer memeId) {
        return commentRepository.findByMemeIdTopSorted(memeId);
    }

    public Comment addComment(Integer userId, Integer memeId, String content, MultipartFile file) {
        // komen harus ada isinya antara teks aja atau aset (gif/img) aja ato ada 22nya
        boolean hasContent = (content != null && !content.trim().isEmpty());
        boolean hasFile = (file != null && !file.isEmpty());

        if (!hasContent && !hasFile) {
            throw new IllegalArgumentException("Komentar harus memiliki teks atau media!");
        }

        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setMemeId(memeId);
        comment.setContent(content);
        comment.setActive(true);

        // kalo ada asset (gif/gambar)
        if (hasFile) {
            try {
                // file.getOriginFilename untuk ambil nama aseli file
                // object.requireNonNull( ) untuk memastikan namanya ga kosong / null, kalo null
                // return null pointer exception
                // StringUtils.cleanPath = buat keamanan, ngehapus .. dan / biar ga bisa ngacak
                // ngacak server
                String originalFileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
                String fileExtension = "";
                int i = originalFileName.lastIndexOf('.');
                if (i > 0)
                    fileExtension = originalFileName.substring(i);
                // ganti nama file jadi nama unique biar ga duplikat namanya / overwrite pas
                // orang upload dgn nama sama
                String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
                // nentuin file path tujuan (relative soalnya fileStorageLocationnya juga
                // relative )
                Path targetLocation = this.fileStorageLocation.resolve(uniqueFileName);
                // copy dari input stream ke target lokasi dan replace yang udah pernah ada
                // (tapi ya keknya ga mungkin soalnya ada UUID yg buat nama unik)
                Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

                // TODO : PASTIIN RESOURCE HANDLER DI KONFIGURASI BIAR BISA DIAKSES BROWSER
                // save dulu path di server (lokal) dan URL publik(di object)
                comment.setMediaFilePath(targetLocation.toString());
                comment.setMediaFileUrl("/uploads/comments/" + uniqueFileName);

                // pilih enum media type (GIF, ato IMAE aja) pake method helper
                String mime = file.getContentType();
                if (mime != null && mime.startsWith("image/gif")) {
                    comment.setMediaType(Comment.CommentMediaType.GIF);
                } else {
                    comment.setMediaType(Comment.CommentMediaType.IMAGE); // Default ke Image jika bukan Gif
                }

            } catch (IOException ex) {
                throw new RuntimeException("Gagal upload gambar komentar", ex);
            }
        }

        return commentRepository.save(comment);
    }

    public boolean toggleUpvoteComment(Integer userId, Integer commentId) {
        return commentRepository.toggleUpvote(userId, commentId);
    }

    public boolean hasUserVoted(Integer userId, Integer commentId) {
        return commentRepository.hasUserVoted(userId, commentId);
    }

    public String deleteComment(Integer commentId, Integer requesterId, String requesterRole) {
        // lihat apakah benar komennya ada di db,panggil repo
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Komentar tidak ditemukan"));

        // user hanya bisa hapus komen punya dia sendiri
        boolean isOwner = comment.getUserId().equals(requesterId);

        // cek apakah yang ingin menghapus moderator / admint bukan
        boolean isModerator = "MODERATOR".equalsIgnoreCase(requesterRole);

        // 4. Validasi Akhir
        if (isOwner || isModerator) {
            commentRepository.delete(commentId); // Soft delete
            return "Komentar berhasil dihapus.";
        } else {
            throw new RuntimeException("AKSES DITOLAK: Anda bukan pemilik komentar ini atau Moderator.");
        }
    }
}
