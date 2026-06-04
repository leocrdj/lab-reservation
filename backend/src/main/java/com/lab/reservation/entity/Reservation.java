package com.lab.reservation.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Reservation {
    private Long id;
    private Long userId;
    private Long labId;
    private LocalDate reserveDate;
    private String timeSlot;
    private String purpose;
    private Integer status;
    private String rejectReason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 关联查询字段
    private String username;
    private String realName;
    private String labName;
    private String labLocation;
}
