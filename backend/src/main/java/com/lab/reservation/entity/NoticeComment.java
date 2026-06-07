package com.lab.reservation.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NoticeComment {
    private Long id;
    private Long noticeId;
    private Long userId;
    private String username;
    private String content;
    private LocalDateTime createTime;
}
