package com.example.pbw_tubes.memes;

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
public class Meme {

    // untuk enum di db : media_type
    public enum MediaType {
        IMAGE, GIF, VIDEO
    }

    private Integer id; // id meme

    @NotNull(message = "User ID tidak boleh kosong")
    private Integer userId; // referensi user yang upload / sedang login

    private Integer categoryId; // Boleh null jika tidak ada kategori

    @NotBlank(message = "Judul meme tidak boleh kosong")
    @Size(max = 150, message = "Judul maksimal 150 karakter")
    private String title;

    private String caption;

    // TODO : BENERIN DDL BIAR KALO DINYALAIN / MATIIN MAKA SEMUA KOLOM KOMENNTAR
    // TODO : BIKIN QUERY UNTUK SEARCH BAR
    // TODO BIKIN FILTER BY TAGS / BY CATEGORY

    @NotNull(message = "Status lock tidak boleh kosong")
    private boolean isLocked = false;

    private boolean isActive = true;

    @NotBlank(message = "File path internal tidak boleh kosong")
    private String filePath; // file path di server mis "uploads/meme_xyz.mp4"

    @NotBlank(message = "File URL publik tidak boleh kosong")
    private String fileUrl; // file di URL publik: "/api/files/meme_xyz.mp4", alesannya biar user ga bisa
                            // "ngacak-ngacak" path file lokal kalo mau liat asset (security)

    @NotNull(message = "Tipe media harus ditentukan")
    private MediaType mediaType; // tipe media 'images', 'gif', ato 'video'

    private String contentType; // MIME Type , intinya sih tipe apa file extensionnya misal image/png,
                                // video/mp4, video/wav
    private Long fileSize; // Ukuran dalam bytes, biar ga usah baca ukuran file 1 - 1 tapi udah ada datanya
                           // di db

    // statistik video (biar ga banyak query join, buat mempercepat query
    private Integer upvoteCount = 0;
    private Integer downvoteCount = 0;
    private Integer commentCount = 0;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}