package com.lab.reservation.service;

import com.lab.reservation.entity.Notice;
import com.lab.reservation.mapper.NoticeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    public List<Notice> findAll() {
        return noticeMapper.findAll();
    }

    public void addNotice(Notice notice) {
        noticeMapper.insert(notice);
    }

    public void deleteNotice(Long id) {
        noticeMapper.deleteById(id);
    }
}
