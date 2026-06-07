package com.lab.reservation.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Notice {
    private Long id;
    private String title;
    private String content;
    private String type;
    private Long userId;
    private String username;
    private Integer likes;
    private Integer commentCount;
    private LocalDateTime createTime;
}
