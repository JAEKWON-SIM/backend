package com.example.backend.controller;

import com.example.backend.service.G2bService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/g2b")
public class G2bController {

    private final G2bService g2bService;

    public G2bController(G2bService g2bService) {
        this.g2bService = g2bService;
    }

    /** 스케줄 시작 (20초 간격 반복) */
    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> start(
            @RequestParam(required = false, defaultValue = "") String keyword) {
        return ResponseEntity.ok(g2bService.start(keyword));
    }

    /** 스케줄 중지 */
    @PostMapping("/stop")
    public ResponseEntity<Map<String, Object>> stop() {
        return ResponseEntity.ok(g2bService.stop());
    }

    /** 현재 상태 + 최근 결과 조회 */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        return ResponseEntity.ok(g2bService.getStatus());
    }
}
