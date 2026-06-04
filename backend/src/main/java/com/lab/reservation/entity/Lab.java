package com.lab.reservation.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Lab {
    private Long id;
    private String name;
    private String location;
    private Integer capacity;
    private String equipment;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
