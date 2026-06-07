package com.lab.reservation.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NoticeLike {
    private Long id;
    private Long noticeId;
    private Long userId;
    private LocalDateTime createTime;
}
