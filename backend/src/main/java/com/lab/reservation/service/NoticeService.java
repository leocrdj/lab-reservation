package com.lab.reservation.service;

import com.lab.reservation.entity.Notice;
import com.lab.reservation.entity.NoticeComment;
import com.lab.reservation.mapper.NoticeMapper;
import com.lab.reservation.mapper.NoticeCommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    @Autowired
    private NoticeCommentMapper noticeCommentMapper;

    public List<Notice> findAll() {
        return noticeMapper.findAll();
    }

    public Notice findById(Long id) {
        return noticeMapper.findById(id);
    }

    public void addNotice(Notice notice) {
        noticeMapper.insert(notice);
    }

    public void deleteNotice(Long id) {
        noticeMapper.deleteById(id);
    }

    public void likeNotice(Long id) {
        noticeMapper.incrementLikes(id);
    }

    public List<NoticeComment> getComments(Long noticeId) {
        return noticeCommentMapper.findByNoticeId(noticeId);
    }

    public void addComment(NoticeComment comment) {
        noticeCommentMapper.insert(comment);
    }

    public void deleteComment(Long id) {
        noticeCommentMapper.deleteById(id);
    }
}
