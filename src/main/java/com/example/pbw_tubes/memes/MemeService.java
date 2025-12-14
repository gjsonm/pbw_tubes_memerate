package com.example.pbw_tubes.memes;

import com.example.pbw_tubes.dto.MemeDto;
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
    private final Path fileStorageLocation;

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

    // ambil Feed (Bisa filter category)
    public List<MemeDto> getFeed(Integer currentUserId, String category) {
        return memeRepository.findAllForFeed(currentUserId, category);
    }

    public List<MemeDto> getTrending(Integer currentUserId) {
        return memeRepository.findTrending(currentUserId);
    }

    public List<MemeDto> getRandom(Integer currentUserId, int limit) {
        return memeRepository.findRandom(currentUserId, limit);
    }

    public MemeDto getMemeDetail(Integer memeId, Integer currentUserId) {
        return memeRepository.findDetailById(memeId, currentUserId);
    }

    public List<MemeDto> searchMemes(String keyword, Integer currentUserId) {
        // Jika keyword kosong, kembalikan kosong atau semua (tergantung kebutuhan)
        if (keyword == null || keyword.trim().isEmpty()) {
            return List.of();
        }
        return memeRepository.searchByTitle(keyword, currentUserId);
    }

    public List<MemeDto> getSavedMemes(Integer currentUserId) {
        return memeRepository.findSavedMemesByUserId(currentUserId);
    }

    public Meme uploadMeme(String title, String caption, Integer userId, Integer categoryId, List<String> tags,
            MultipartFile file) {
        if (file.isEmpty())
            throw new RuntimeException("Gagal: File tidak boleh kosong.");

        try {
            // file.getOriginFilename untuk ambil nama aseli file
            // object.requireNonNull( ) untuk memastikan namanya ga kosong / null, kalo null
            // return null pointer exception
            // StringUtils.cleanPath = buat keamanan, ngehapus .. dan / biar ga bisa ngacak
            // ngacak server
            String fileName = UUID.randomUUID() + "_"
                    + StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
            // nentuin file path tujuan (relative soalnya fileStorageLocationnya juga
            // relative )
            Path targetLocation = this.fileStorageLocation.resolve(fileName);
            // copy dari input stream ke target lokasi dan replace yang udah pernah ada
            // (tapi ya keknya ga mungkin soalnya ada UUID yg buat nama unik)
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // ngambil tipe mime (yang juga dipake di backend, db, dan frontend)
            Meme meme = new Meme();
            meme.setTitle(title);
            meme.setCaption(caption);
            meme.setUserId(userId);

            meme.setCategoryId(categoryId);

            // TODO : PASTIIN RESOURCE HANDLER DI KONFIGURASI BIAR BISA DIAKSES BROWSER
            // save dulu path di server (lokal) dan URL publik(di object)
            meme.setFilePath(targetLocation.toString());
            meme.setFileUrl("/uploads/memes/" + fileName);
            meme.setContentType(file.getContentType());
            meme.setFileSize(file.getSize());

            // pilih enum media type (GIF, IMG, ato VIDEO) pake method helper
            String mime = file.getContentType();
            if (mime != null && mime.startsWith("image/gif")) {
                meme.setMediaType(Meme.MediaType.GIF);
            } else if (mime != null && mime.startsWith("video/")) {
                meme.setMediaType(Meme.MediaType.VIDEO);
            } else {
                meme.setMediaType(Meme.MediaType.IMAGE); // jaga jaga kalo masih ada yg lolos set aja ke image
            }

            meme.setLocked(false);
            meme.setActive(true);

            Meme savedMeme = memeRepository.save(meme);
            if (tags != null && !tags.isEmpty()) {
                memeRepository.addTagsToMeme(savedMeme.getId(), tags);
            }

            return savedMeme;

        } catch (IOException ex) {
            throw new RuntimeException("Gagal upload file", ex);
        }
    }

    public void deleteMeme(Integer id, Integer requesterId, String requesterRole) {

        Meme meme = memeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meme tidak ditemukan"));

        // cek apakah yang ingin menghapus adalah pemilik atau moderator
        boolean isOwner = meme.getUserId().equals(requesterId);

        boolean isModerator = "MODERATOR".equalsIgnoreCase(requesterRole);

        if (isOwner || isModerator) {
            memeRepository.delete(id); // sodt deletee
        } else {
            throw new RuntimeException("Akses Ditolak: Anda bukan pemilik meme ini atau Moderator.");
        }
    }

    public boolean toggleUpvote(Integer userId, Integer memeId) {
        return memeRepository.toggleUpvote(userId, memeId);
    }

    public boolean hasUserVoted(Integer userId, Integer memeId) {
        return memeRepository.hasUserVoted(userId, memeId);
    }

    public void toggleSaveMeme(Integer userId, Integer memeId) {
        if (memeRepository.isSaved(userId, memeId)) {
            memeRepository.unsaveMeme(userId, memeId);
        } else {
            memeRepository.saveMeme(userId, memeId);
        }
    }

    public boolean isMemeSaved(Integer userId, Integer memeId) {
        return memeRepository.isSaved(userId, memeId);
    }

    public List<Meme> getMemeForUser(Integer userId) {
        return memeRepository.findByUserId(userId);
    }

    public List<MemeDto> getTrendingWeekly(Integer userId) {
        return memeRepository.findTrendingWeekly(userId);
    }

    public int countMemes(Integer categoryId) {
        if (categoryId == null)
            return memeRepository.countAllMemes();
        else
            return memeRepository.countMemesByCategory(categoryId);
    }

    public List<MemeDto> getMemeWithPagination(Integer categoryId, int limit, int offset) {
        if (categoryId == null)
            return memeRepository.findAllWithPagination(limit, offset);
        else
            return memeRepository.findByCategoryWithPagination(categoryId, limit, offset);
    }

    public void setLockStatus(Integer memeId, Integer requesterId, String requesterRole, boolean locked) {
        // cuma pemilik meme atau admin yang bisa ngelock komen
        Meme meme = memeRepository.findById(memeId)
                .orElseThrow(() -> new RuntimeException("Meme tidak ditemukan"));

        boolean isOwner = meme.getUserId().equals(requesterId);
        boolean isModerator = "MODERATOR".equalsIgnoreCase(requesterRole);

        if (isOwner || isModerator) {
            memeRepository.updateLockStatus(memeId, locked);
        } else {
            throw new RuntimeException("Akses Ditolak: Anda bukan pemilik meme ini.");
        }
    }

    public List<MemeDto> getTrendingWeekly() {
        return memeRepository.findTrendingWeekly(0);
    }

    public List<MemeDto> getTop10Memes() {
        return memeRepository.findTop10ByUpvoteCount();
    }

    public List<MemeDto> getLikedMemes(Integer currentUserId) {
        return memeRepository.findLikedMemesByUserId(currentUserId);
    }
}
