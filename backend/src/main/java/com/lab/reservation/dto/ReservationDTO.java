package com.lab.reservation.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class ReservationDTO {
    @NotNull(message = "实验室ID不能为空")
    private Long labId;

    @NotNull(message = "预约日期不能为空")
    private String reserveDate;

    @NotNull(message = "时间段不能为空")
    private String timeSlot;

    private String purpose;
}
