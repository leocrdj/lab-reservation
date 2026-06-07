package com.lab.reservation.mapper;

import com.lab.reservation.entity.NoticeComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface NoticeCommentMapper {

    List<NoticeComment> findByNoticeId(@Param("noticeId") Long noticeId);

    int insert(NoticeComment comment);

    int deleteById(@Param("id") Long id);
}
