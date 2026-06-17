package com.example.backend.controller;

import com.example.backend.dto.PageResponse;
import com.example.backend.entity.Schedule;
import com.example.backend.entity.ScheduleDetail;
import com.example.backend.entity.ComUser;
import com.example.backend.service.ScheduleService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<Schedule>> findAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        return ResponseEntity.ok(scheduleService.findAll(user.getUserno(), page, size));
    }

    @GetMapping("/month")
    public ResponseEntity<List<ScheduleDetail>> findMonth(
            @RequestParam int year,
            @RequestParam int month,
            HttpSession session) {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        return ResponseEntity.ok(scheduleService.findMonthDetails(user.getUserno(), year, month));
    }

    @GetMapping("/{ssno}")
    public ResponseEntity<Schedule> findBySsno(@PathVariable Integer ssno) {
        Schedule s = scheduleService.findBySsno(ssno);
        if (s == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(s);
    }

    @PostMapping
    public ResponseEntity<Schedule> create(@RequestBody Map<String, Object> body, HttpSession session) {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        Schedule schedule = parseSchedule(body);
        schedule.setUserno(user.getUserno());
        List<ScheduleDetail> details = parseDetails(body);
        return ResponseEntity.ok(scheduleService.create(schedule, details));
    }

    @PutMapping("/{ssno}")
    public ResponseEntity<Void> update(@PathVariable Integer ssno,
                                       @RequestBody Map<String, Object> body,
                                       HttpSession session) {
        Schedule schedule = parseSchedule(body);
        schedule.setSsno(ssno);
        List<ScheduleDetail> details = parseDetails(body);
        scheduleService.update(schedule, details);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{ssno}")
    public ResponseEntity<Void> delete(@PathVariable Integer ssno) {
        scheduleService.delete(ssno);
        return ResponseEntity.ok().build();
    }

    @SuppressWarnings("unchecked")
    private Schedule parseSchedule(Map<String, Object> body) {
        Schedule s = new Schedule();
        s.setSstitle((String) body.get("sstitle"));
        s.setSstype((String) body.get("sstype"));
        s.setSsstartdate((String) body.get("ssstartdate"));
        s.setSsstarthour((String) body.get("ssstarthour"));
        s.setSsstartminute((String) body.get("ssstartminute"));
        s.setSsenddate((String) body.get("ssenddate"));
        s.setSsendhour((String) body.get("ssendhour"));
        s.setSsendminute((String) body.get("ssendminute"));
        s.setSsrepeattype((String) body.get("ssrepeattype"));
        s.setSsrepeatoption((String) body.get("ssrepeatoption"));
        s.setSsrepeatend((String) body.get("ssrepeatend"));
        s.setSscontents((String) body.get("sscontents"));
        s.setSsisopen((String) body.get("ssisopen"));
        return s;
    }

    @SuppressWarnings("unchecked")
    private List<ScheduleDetail> parseDetails(Map<String, Object> body) {
        Object raw = body.get("details");
        if (raw == null) return null;
        List<Map<String, Object>> rawList = (List<Map<String, Object>>) raw;
        return rawList.stream().map(m -> {
            ScheduleDetail d = new ScheduleDetail();
            d.setSddate((String) m.get("sddate"));
            d.setSdhour((String) m.get("sdhour"));
            d.setSdminute((String) m.get("sdminute"));
            return d;
        }).toList();
    }
}
