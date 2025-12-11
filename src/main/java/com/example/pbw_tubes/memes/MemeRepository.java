package com.example.pbw_tubes.memes;

import java.util.List;
import java.util.Optional;

public interface MemeRepository {
    List<Meme> findAll();

    Optional<Meme> findById(Integer id);

    Meme save(Meme meme);

    int delete(Integer id);

    List<Meme> findTop10Trending();

    List<Meme> findByUserId(Integer userId);

    List<Meme> searchByTitle(String keyword);

    List<Meme> searchByTitleOrderByUpvote(String keyword);

    List<Meme> findByCategoryId(Integer categoryId);

    List<Meme> findByCategoryIdOrderByUpvote(Integer categoryId);

    List<Meme> findByTagId(Integer tagId);

    List<Meme> findByTagIdOrderByUpvote(Integer tagId);

    void updateLockStatus(Integer memeId, boolean isLocked);

    void saveMeme(Integer userId, Integer memeId);

    void unsaveMeme(Integer userId, Integer memeId);

    List<Meme> findSavedMemesByUserId(Integer userId);

    boolean isSaved(Integer userId, Integer memeId);

    boolean toggleUpvote(Integer userId, Integer memeId); // Return true jika jadi Like, false jika Unlike

    boolean hasUserVoted(Integer userId, Integer memeId);

}
