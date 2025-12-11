package com.example.pbw_tubes.memes;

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
public class MemeService {

    @Autowired
    private MemeRepository memeRepository;

    // path untuk nyimpen meme(relative ke project ini)
    private Path fileStorageLocation;

    public MemeService() {

        // kalo blm ada folder /uploads/meme buat, kalo udah ada lanjoot aja
        this.fileStorageLocation = Paths.get("src/main/resources/static/uploads/memes")
                .toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Tidak bisa membuat folder upload.", ex);
        }
    }

    public List<Meme> getAllMemes() {
        return memeRepository.findAll();
    }

    public List<Meme> getTrendingMemes() {
        return memeRepository.findTop10Trending();
    }

    public Meme getMemeById(Integer id) {
        return memeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meme tidak ditemukan dengan ID: " + id));
    }

    public Meme uploadMeme(String title, String caption, Integer userId, MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("Gagal: File tidak boleh kosong.");
        }

        try {
            // file.getOriginFilename untuk ambil nama aseli file
            // object.requireNonNull( ) untuk memastikan namanya ga kosong / null, kalo null
            // return null pointer exception
            // StringUtils.cleanPath = buat keamanan, ngehapus .. dan / biar ga bisa ngacak
            // ngacak server
            String originalFileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
            // dapetin extension file dari nama file
            String fileExtension = "";
            int i = originalFileName.lastIndexOf('.');
            if (i > 0) {
                fileExtension = originalFileName.substring(i); // misal .jpg
            }
            // ganti nama file jadi nama unique biar ga duplikat namanya / overwrite pas
            // orang upload dgn nama sama
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;

            // simpen meme di folder server

            // nentuin file path tujuan (relative soalnya fileStorageLocationnya juga
            // relative )
            Path targetLocation = this.fileStorageLocation.resolve(uniqueFileName);
            // copy dari input stream ke target lokasi dan replace yang udah pernah ada
            // (tapi ya keknya ga mungkin soalnya ada UUID yg buat nama unik)
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // ngambil tipe mime (yang juga dipake di backend, db, dan frontend)
            String contentType = file.getContentType();
            // pilih enum media type (GIF, IMG, ato VIDEO) pake method helper
            Meme.MediaType mediaType = determineMediaType(contentType);

            Meme meme = new Meme();
            meme.setTitle(title);
            meme.setCaption(caption);
            meme.setUserId(userId);

            // TODO : PASTIIN RESOURCE HANDLER DI KONFIGURASI BIAR BISA DIAKSES BROWSER
            // save dulu path di server (lokal) dan URL publik(di object)
            meme.setFilePath(targetLocation.toString());
            meme.setFileUrl("/uploads/memes/" + uniqueFileName);

            meme.setMediaType(mediaType);
            meme.setContentType(contentType);
            meme.setFileSize(file.getSize());
            meme.setLocked(false);

            return memeRepository.save(meme);

        } catch (IOException ex) {
            throw new RuntimeException("Gagal menyimpan file " + title, ex);
        }
    }

    public void deleteMeme(Integer id) {
        memeRepository.delete(id);
    }

    // method helper buat nentuin enum
    private Meme.MediaType determineMediaType(String mimeType) {
        // defaultnya diset image aja biar ga eror
        if (mimeType == null)
            return Meme.MediaType.IMAGE;

        if (mimeType.startsWith("image/gif")) {
            return Meme.MediaType.GIF;
        } else if (mimeType.startsWith("video/")) {
            return Meme.MediaType.VIDEO;
        } else if (mimeType.startsWith("image/")) {
            return Meme.MediaType.IMAGE;
        }
        return Meme.MediaType.IMAGE; // jaga jaga kalo masih ada yg lolos set aja ke image
    }

    public List<Meme> searchMemes(String keyword) {
        // Jika keyword kosong, kembalikan kosong atau semua (tergantung kebutuhan)
        if (keyword == null || keyword.trim().isEmpty()) {
            return List.of();
        }
        return memeRepository.searchByTitle(keyword);
    }

    public void toggleSaveMeme(Integer userId, Integer memeId) {
        if (memeRepository.isSaved(userId, memeId)) {
            memeRepository.unsaveMeme(userId, memeId);
        } else {
            memeRepository.saveMeme(userId, memeId);
        }
    }

    public List<Meme> getSavedMemes(Integer userId) {
        return memeRepository.findSavedMemesByUserId(userId);
    }

    public boolean isMemeSaved(Integer userId, Integer memeId) {
        return memeRepository.isSaved(userId, memeId);
    }

    public boolean toggleUpvote(Integer userId, Integer memeId) {
        return memeRepository.toggleUpvote(userId, memeId);
    }

    public boolean hasUserVoted(Integer userId, Integer memeId) {
        return memeRepository.hasUserVoted(userId, memeId);
    }
}