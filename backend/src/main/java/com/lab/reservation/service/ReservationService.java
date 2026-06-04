package com.lab.reservation.service;

import com.lab.reservation.dto.AuditDTO;
import com.lab.reservation.dto.ReservationDTO;
import com.lab.reservation.entity.Reservation;
import com.lab.reservation.mapper.ReservationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;

    public List<Reservation> findByUserId(Long userId) {
        return reservationMapper.findByUserId(userId);
    }

    public List<Reservation> findAll() {
        return reservationMapper.findAll();
    }

    public Reservation findById(Long id) {
        return reservationMapper.findById(id);
    }

    public void createReservation(Long userId, ReservationDTO dto) {
        // 检查时间冲突
        int conflict = reservationMapper.countConflict(dto.getLabId(), dto.getReserveDate(), dto.getTimeSlot());
        if (conflict > 0) {
            throw new RuntimeException("该实验室在此时间段已有预约，请选择其他时间");
        }
        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setLabId(dto.getLabId());
        reservation.setReserveDate(LocalDate.parse(dto.getReserveDate()));
        reservation.setTimeSlot(dto.getTimeSlot());
        reservation.setPurpose(dto.getPurpose());
        reservation.setStatus(0); // 待审核
        reservationMapper.insert(reservation);
    }

    public void cancelReservation(Long id, Long userId) {
        Reservation reservation = reservationMapper.findById(id);
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }
        if (!reservation.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此预约");
        }
        if (reservation.getStatus() != 0 && reservation.getStatus() != 1) {
            throw new RuntimeException("当前状态不可取消");
        }
        Reservation update = new Reservation();
        update.setId(id);
        update.setStatus(3); // 已取消
        reservationMapper.updateStatus(update);
    }

    public void auditReservation(Long id, AuditDTO dto) {
        Reservation reservation = reservationMapper.findById(id);
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }
        if (reservation.getStatus() != 0) {
            throw new RuntimeException("只能审核待审核状态的预约");
        }
        Reservation update = new Reservation();
        update.setId(id);
        update.setStatus(dto.getStatus());
        if (dto.getStatus() == 2 && dto.getRejectReason() != null) {
            update.setRejectReason(dto.getRejectReason());
        }
        reservationMapper.updateStatus(update);
    }
}
