package com.lab.reservation.mapper;

import com.lab.reservation.entity.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ReservationMapper {

    List<Reservation> findByUserId(@Param("userId") Long userId);

    List<Reservation> findAll();

    Reservation findById(@Param("id") Long id);

    int insert(Reservation reservation);

    int updateStatus(Reservation reservation);

    // 检查同一实验室同一日期同一时间段是否已有预约
    int countConflict(@Param("labId") Long labId,
                      @Param("reserveDate") String reserveDate,
                      @Param("timeSlot") String timeSlot);
}
