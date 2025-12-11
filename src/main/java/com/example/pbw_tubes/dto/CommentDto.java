package com.example.pbw_tubes.dto;

import com.example.pbw_tubes.comments.Comment;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommentDto {
    private Integer id;
    private Integer userId;
    private Integer memeId;
    private String content;
    private String mediaFileUrl;
    private Comment.CommentMediaType mediaType;
    private Integer upvoteCount;
    private LocalDateTime createdAt;
    //biar frontend tau apakah user udah pernah like blm
    private boolean likedByCurrentUser;
    //buat tau siapa nama yg komen dan foto profilenya
    private String username;        
    private String userProfilePic;  

}