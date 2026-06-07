package com.lab.reservation.controller;

import com.lab.reservation.common.Result;
import com.lab.reservation.entity.Notice;
import com.lab.reservation.entity.NoticeComment;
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

    @GetMapping("/detail/{id}")
    public Result<Notice> detail(@PathVariable Long id) {
        return Result.success(noticeService.findById(id));
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Notice notice, @RequestAttribute("userId") Long userId) {
        notice.setUserId(userId);
        noticeService.addNotice(notice);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.deleteNotice(id);
        return Result.success();
    }

    @PostMapping("/like/{id}")
    public Result<Boolean> like(@PathVariable Long id, @RequestParam Long userId) {
        boolean liked = noticeService.toggleLike(id, userId);
        return Result.success(liked);
    }

    @GetMapping("/like/status")
    public Result<Boolean> likeStatus(@RequestParam Long noticeId, @RequestParam Long userId) {
        return Result.success(noticeService.isLiked(noticeId, userId));
    }

    @GetMapping("/comment/{noticeId}")
    public Result<List<NoticeComment>> comments(@PathVariable Long noticeId) {
        return Result.success(noticeService.getComments(noticeId));
    }

    @PostMapping("/comment")
    public Result<Void> addComment(@RequestBody NoticeComment comment) {
        noticeService.addComment(comment);
        return Result.success();
    }

    @DeleteMapping("/comment/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        noticeService.deleteComment(id);
        return Result.success();
    }
}
