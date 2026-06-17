package com.example.backend.service;

import com.example.backend.dto.PageResponse;
import com.example.backend.entity.Schedule;
import com.example.backend.entity.ScheduleDetail;
import com.example.backend.mapper.ScheduleMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScheduleService {

    private final ScheduleMapper scheduleMapper;

    public ScheduleService(ScheduleMapper scheduleMapper) {
        this.scheduleMapper = scheduleMapper;
    }

    public PageResponse<Schedule> findAll(Integer userno, int page, int size) {
        int offset = (page - 1) * size;
        List<Schedule> list = scheduleMapper.findAll(userno, offset, size);
        int total = scheduleMapper.countAll(userno);
        return new PageResponse<>(list, total, page, size);
    }

    public Schedule findBySsno(Integer ssno) {
        Schedule schedule = scheduleMapper.findBySsno(ssno);
        if (schedule != null) {
            schedule.setDetails(scheduleMapper.findDetails(ssno, 0, 0));
        }
        return schedule;
    }

    public List<ScheduleDetail> findMonthDetails(Integer userno, int year, int month) {
        return scheduleMapper.findDetails(null, year, month);
    }

    public Schedule create(Schedule schedule, List<ScheduleDetail> details) {
        scheduleMapper.insert(schedule);
        if (details != null) {
            for (int i = 0; i < details.size(); i++) {
                ScheduleDetail d = details.get(i);
                d.setSsno(schedule.getSsno());
                d.setSdseq(i + 1);
                scheduleMapper.insertDetail(d);
            }
        }
        return schedule;
    }

    public void update(Schedule schedule, List<ScheduleDetail> details) {
        scheduleMapper.update(schedule);
        scheduleMapper.deleteDetails(schedule.getSsno());
        if (details != null) {
            for (int i = 0; i < details.size(); i++) {
                ScheduleDetail d = details.get(i);
                d.setSsno(schedule.getSsno());
                d.setSdseq(i + 1);
                scheduleMapper.insertDetail(d);
            }
        }
    }

    public void delete(Integer ssno) {
        scheduleMapper.deleteDetails(ssno);
        scheduleMapper.delete(ssno);
    }
}
