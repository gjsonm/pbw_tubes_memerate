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
}