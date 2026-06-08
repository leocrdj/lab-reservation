package com.lab.reservation.controller;

import com.lab.reservation.common.Result;
import com.lab.reservation.entity.Lab;
import com.lab.reservation.entity.Reservation;
import com.lab.reservation.mapper.LabMapper;
import com.lab.reservation.mapper.ReservationMapper;
import com.lab.reservation.mapper.NoticeMapper;
import com.lab.reservation.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stat")
public class StatController {

    @Autowired
    private LabMapper labMapper;
    @Autowired
    private ReservationMapper reservationMapper;
    @Autowired
    private NoticeMapper noticeMapper;
    @Autowired
    private UserMapper userMapper;

    // 总览数据
    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> data = new HashMap<>();
        data.put("labCount", labMapper.findAll().size());
        data.put("reservationCount", reservationMapper.findAll().size());
        data.put("noticeCount", noticeMapper.findAll().size());
        data.put("userCount", userMapper.findAll().size());
        return Result.success(data);
    }

    // 各实验室预约数量（柱状图）
    @GetMapping("/reservation-by-lab")
    public Result<List<Map<String, Object>>> reservationByLab() {
        List<Reservation> reservations = reservationMapper.findAll();
        List<Lab> labs = labMapper.findAll();
        Map<Long, String> labNames = new HashMap<>();
        for (Lab l : labs) {
            labNames.put(l.getId(), l.getName());
        }
        Map<Long, Integer> countMap = new HashMap<>();
        for (Reservation r : reservations) {
            countMap.merge(r.getLabId(), 1, Integer::sum);
        }
        List<Map<String, Object>> data = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : countMap.entrySet()) {
            Map<String, Object> m = new HashMap<>();
            m.put("name", labNames.getOrDefault(entry.getKey(), "未知"));
            m.put("value", entry.getValue());
            data.add(m);
        }
        data.sort((a, b) -> (int) b.get("value") - (int) a.get("value"));
        if (data.size() > 8) data = data.subList(0, 8);
        return Result.success(data);
    }

    // 预约状态分布（饼图1）
    @GetMapping("/reservation-status")
    public Result<List<Map<String, Object>>> reservationStatus() {
        List<Reservation> all = reservationMapper.findAll();
        int pending = 0, approved = 0, rejected = 0, cancelled = 0;
        for (Reservation r : all) {
            switch (r.getStatus()) {
                case 0: pending++; break;
                case 1: approved++; break;
                case 2: rejected++; break;
                case 3: cancelled++; break;
            }
        }
        List<Map<String, Object>> data = new ArrayList<>();
        Map<String, Object> m1 = new HashMap<>(); m1.put("name", "待审核"); m1.put("value", pending); data.add(m1);
        Map<String, Object> m2 = new HashMap<>(); m2.put("name", "已通过"); m2.put("value", approved); data.add(m2);
        Map<String, Object> m3 = new HashMap<>(); m3.put("name", "已拒绝"); m3.put("value", rejected); data.add(m3);
        Map<String, Object> m4 = new HashMap<>(); m4.put("name", "已取消"); m4.put("value", cancelled); data.add(m4);
        return Result.success(data);
    }

    // 实验室可用状态（饼图2）
    @GetMapping("/lab-status")
    public Result<List<Map<String, Object>>> labStatus() {
        List<Lab> all = labMapper.findAll();
        int available = 0, unavailable = 0;
        for (Lab l : all) {
            if (l.getStatus() == 1) available++; else unavailable++;
        }
        List<Map<String, Object>> data = new ArrayList<>();
        Map<String, Object> m1 = new HashMap<>(); m1.put("name", "可用"); m1.put("value", available); data.add(m1);
        Map<String, Object> m2 = new HashMap<>(); m2.put("name", "不可用"); m2.put("value", unavailable); data.add(m2);
        return Result.success(data);
    }
}
