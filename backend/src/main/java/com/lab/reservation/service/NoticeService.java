package com.lab.reservation.service;

import com.lab.reservation.entity.Notice;
import com.lab.reservation.entity.NoticeComment;
import com.lab.reservation.entity.NoticeLike;
import com.lab.reservation.mapper.NoticeMapper;
import com.lab.reservation.mapper.NoticeCommentMapper;
import com.lab.reservation.mapper.NoticeLikeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    @Autowired
    private NoticeCommentMapper noticeCommentMapper;

    @Autowired
    private NoticeLikeMapper noticeLikeMapper;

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

    public void unlikeNotice(Long id) {
        noticeMapper.decrementLikes(id);
    }

    /**
     * 切换点赞状态，返回true表示已点赞，false表示已取消
     */
    public boolean toggleLike(Long noticeId, Long userId) {
        NoticeLike existing = noticeLikeMapper.findByNoticeIdAndUserId(noticeId, userId);
        if (existing != null) {
            noticeLikeMapper.deleteByNoticeIdAndUserId(noticeId, userId);
            noticeMapper.decrementLikes(noticeId);
            return false;
        } else {
            NoticeLike like = new NoticeLike();
            like.setNoticeId(noticeId);
            like.setUserId(userId);
            noticeLikeMapper.insert(like);
            noticeMapper.incrementLikes(noticeId);
            return true;
        }
    }

    public boolean isLiked(Long noticeId, Long userId) {
        return noticeLikeMapper.findByNoticeIdAndUserId(noticeId, userId) != null;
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
