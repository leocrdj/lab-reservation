package com.lab.reservation.mapper;

import com.lab.reservation.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface NoticeMapper {

    List<Notice> findAll();

    int insert(Notice notice);

    int deleteById(@Param("id") Long id);
}
