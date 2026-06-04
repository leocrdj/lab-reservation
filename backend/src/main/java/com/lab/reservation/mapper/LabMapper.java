package com.lab.reservation.mapper;

import com.lab.reservation.entity.Lab;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface LabMapper {

    List<Lab> findAll();

    Lab findById(@Param("id") Long id);

    int insert(Lab lab);

    int update(Lab lab);

    int deleteById(@Param("id") Long id);
}
