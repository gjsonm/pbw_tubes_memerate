package com.example.pbw_tubes.dto;

import com.example.pbw_tubes.memes.Meme;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class MemeDto {
    private Integer id;
    private Integer userId;
    private String title;
    private String caption;
    private String fileUrl;
    private Meme.MediaType mediaType;
    private String contentType;

    //   buat show statistik di frontend ju
    private Integer upvoteCount;
    private Integer commentCount;
    private LocalDateTime createdAt;

    //   buat tar frontend nentuin apakah udah perna like blm, udah perna saved blm
    private boolean likedByCurrentUser;
    private boolean savedByCurrentUser;
    private boolean locked;

    //buat tau siapa yang uploadnya
    private String username;
    private String userProfilePic;

    //kalo kategori itu buat filter (kategorinya dimasukkin sama admin), kalau tag bisa filtering juga tapi tagnya diinput oleh user
    private String categoryName; 
    private List<String> tags;
}
