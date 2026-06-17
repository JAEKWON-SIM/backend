package com.example.backend.controller;

import com.example.backend.dto.PageResponse;
import com.example.backend.entity.ComCode;
import com.example.backend.service.CodeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/code")
public class CodeController {

    private final CodeService codeService;

    public CodeController(CodeService codeService) {
        this.codeService = codeService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<ComCode>> findAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(codeService.findAll(keyword, page, size));
    }

    @GetMapping("/class/{classno}")
    public ResponseEntity<List<ComCode>> findByClassno(@PathVariable Integer classno) {
        return ResponseEntity.ok(codeService.findByClassno(classno));
    }

    @PostMapping
    public ResponseEntity<Void> create(@RequestBody ComCode code) {
        codeService.create(code);
        return ResponseEntity.ok().build();
    }

    @PutMapping
    public ResponseEntity<Void> update(@RequestBody ComCode code) {
        codeService.update(code);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{classno}/{codecd}")
    public ResponseEntity<Void> delete(@PathVariable Integer classno, @PathVariable String codecd) {
        codeService.delete(classno, codecd);
        return ResponseEntity.ok().build();
    }
}
