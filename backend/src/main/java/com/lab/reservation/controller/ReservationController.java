package com.lab.reservation.controller;

import com.lab.reservation.common.Result;
import com.lab.reservation.dto.AuditDTO;
import com.lab.reservation.dto.ReservationDTO;
import com.lab.reservation.entity.Reservation;
import com.lab.reservation.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    // 学生提交预约
    @PostMapping("/create")
    public Result<Void> create(@RequestAttribute("userId") Long userId,
                               @RequestBody ReservationDTO dto) {
        reservationService.createReservation(userId, dto);
        return Result.success();
    }

    // 学生查看自己的预约
    @GetMapping("/my")
    public Result<List<Reservation>> myReservations(@RequestAttribute("userId") Long userId) {
        return Result.success(reservationService.findByUserId(userId));
    }

    // 学生取消预约
    @PutMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id,
                               @RequestAttribute("userId") Long userId) {
        reservationService.cancelReservation(id, userId);
        return Result.success();
    }

    // 管理员查看所有预约
    @GetMapping("/all")
    public Result<List<Reservation>> allReservations() {
        return Result.success(reservationService.findAll());
    }

    // 管理员审核预约
    @PutMapping("/audit/{id}")
    public Result<Void> audit(@PathVariable Long id,
                              @RequestBody AuditDTO dto) {
        reservationService.auditReservation(id, dto);
        return Result.success();
    }
}
