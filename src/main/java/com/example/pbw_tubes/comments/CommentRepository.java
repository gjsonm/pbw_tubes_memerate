package com.example.pbw_tubes.comments;

import java.util.List;
import java.util.Optional;

public interface CommentRepository {
    Comment save(Comment comment);
    Optional<Comment> findById(Integer id);
    int delete(Integer id);
    List<Comment> findByMemeId(Integer memeId);
    List<Comment> findByMemeIdTopSorted(Integer memeId);
    boolean toggleUpvote(Integer userId, Integer commentId);
    boolean hasUserVoted(Integer userId, Integer commentId);
}
