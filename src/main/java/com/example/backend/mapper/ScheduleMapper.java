package com.example.backend.mapper;

import com.example.backend.entity.Schedule;
import com.example.backend.entity.ScheduleDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ScheduleMapper {
    List<Schedule> findAll(@Param("userno") Integer userno,
                           @Param("offset") int offset, @Param("limit") int limit);
    int countAll(@Param("userno") Integer userno);
    Schedule findBySsno(@Param("ssno") Integer ssno);
    void insert(Schedule schedule);
    void update(Schedule schedule);
    void delete(Integer ssno);

    List<ScheduleDetail> findDetails(@Param("ssno") Integer ssno,
                                     @Param("year") int year, @Param("month") int month);
    void insertDetail(ScheduleDetail detail);
    void deleteDetails(Integer ssno);
}
