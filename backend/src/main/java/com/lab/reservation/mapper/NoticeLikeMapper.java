package com.lab.reservation.mapper;

import com.lab.reservation.entity.NoticeLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface NoticeLikeMapper {

    NoticeLike findByNoticeIdAndUserId(@Param("noticeId") Long noticeId, @Param("userId") Long userId);

    int insert(NoticeLike noticeLike);

    int deleteByNoticeIdAndUserId(@Param("noticeId") Long noticeId, @Param("userId") Long userId);
}
