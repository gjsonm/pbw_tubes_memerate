package com.example.pbw_tubes.comments;

import java.util.List;
import java.util.Optional;

import com.example.pbw_tubes.dto.CommentDto;

public interface CommentRepository {
    Comment save(Comment comment);

    Optional<Comment> findById(Integer id);

    int delete(Integer id);

    List<CommentDto> findByMemeId(Integer memeId, Integer currentUserId);

    List<CommentDto> findByMemeIdTopSorted(Integer memeId, Integer currentUserId);

    boolean toggleUpvote(Integer userId, Integer commentId);

    boolean hasUserVoted(Integer userId, Integer commentId);
}
