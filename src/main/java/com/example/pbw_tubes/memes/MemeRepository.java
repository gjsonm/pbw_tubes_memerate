package com.example.pbw_tubes.memes;

import java.util.List;
import java.util.Optional;

import com.example.pbw_tubes.dto.MemeDto;

public interface MemeRepository {

  Meme save(Meme meme);

  Optional<Meme> findById(Integer id);

  int delete(Integer id);

  List<MemeDto> findAllForFeed(Integer currentUserId);

  List<MemeDto> findAllForFeed(Integer currentUserId, String category);

  List<MemeDto> findTrending(Integer currentUserId);

  List<MemeDto> findTrendingWeekly(Integer currentUserId);

  List<MemeDto> findRandom(Integer currentUserId, int limit);

  List<MemeDto> searchByTitle(String keyword, Integer currentUserId);

  List<MemeDto> searchByTitleOrderByUpvote(String keyword, Integer currentUserId);

  MemeDto findDetailById(Integer memeId, Integer currentUserId);

  List<MemeDto> findSavedMemesByUserId(Integer userId);

  void saveMeme(Integer userId, Integer memeId);

  void unsaveMeme(Integer userId, Integer memeId);

  boolean isSaved(Integer userId, Integer memeId);

  boolean toggleUpvote(Integer userId, Integer memeId);

  boolean hasUserVoted(Integer userId, Integer memeId);

  void updateLockStatus(Integer memeId, boolean isLocked);

  List<Meme> findByUserId(Integer userId);

  List<MemeDto> findByCategoryId(Integer categoryId, Integer currentUserId);

  List<MemeDto> findByCategoryIdOrderByUpvote(Integer categoryId, Integer currentUserId);

  List<MemeDto> findByTagId(Integer tagId, Integer currentUserId);

  List<MemeDto> findByTagIdOrderByUpvote(Integer tagId, Integer currentUserId);
  
  List<MemeDto> findTop10ByUpvoteCount();

  void addTagsToMeme(Integer memeId, List<String> tags);

  // pagination dan filtering buat di bagian admin
  List<MemeDto> findAllWithPagination(int limit, int offset);

  List<MemeDto> findByCategoryWithPagination(Integer categoryId, int limit, int offset);

  int countAllMemes();

  int countMemesByCategory(Integer categoryId);

  List<MemeDto> findLikedMemesByUserId(Integer userId);
}
