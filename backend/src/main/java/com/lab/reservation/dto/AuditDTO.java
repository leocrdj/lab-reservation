package com.lab.reservation.dto;

import lombok.Data;

@Data
public class AuditDTO {
    private Integer status;
    private String rejectReason;
}
