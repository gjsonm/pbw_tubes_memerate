package com.example.pbw_tubes.comments;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comment {

    public enum CommentMediaType {
        IMAGE, GIF
    }

    private Integer id; // id komen

    @NotNull(message = "User ID tidak boleh kosong")
    private Integer userId; // referensi user yang komen

    @NotNull(message = "Meme ID tidak boleh ksoong")
    private Integer memeId; // meme yang dikomen (one(meme) to many(komen))

    private String content; // wajib ada komennya kaloga ngapain komen

    @NotNull(message = "Status aktif/nonaktif harus ada")
    private boolean isActive; // kalo aktif adrtinya delete(oleh admint)


    private Integer upvoteCount = 0;

    // fitur buat komen as a gif / gambar (mirip tiktok sama ig )
    private String mediaFilePath; // Path internal server
    private String mediaFileUrl; // URL publik untuk frontend
    private CommentMediaType mediaType; // IMAGE atau GIF

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}