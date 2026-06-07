package com.lab.reservation.controller;

import com.lab.reservation.common.Result;
import com.lab.reservation.entity.Notice;
import com.lab.reservation.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/list")
    public Result<List<Notice>> list() {
        return Result.success(noticeService.findAll());
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Notice notice) {
        noticeService.addNotice(notice);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.deleteNotice(id);
        return Result.success();
    }
}
