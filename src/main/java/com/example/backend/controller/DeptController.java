package com.example.backend.controller;

import com.example.backend.entity.ComDept;
import com.example.backend.service.DeptService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dept")
public class DeptController {

    private final DeptService deptService;

    public DeptController(DeptService deptService) {
        this.deptService = deptService;
    }

    @GetMapping
    public ResponseEntity<List<ComDept>> findAll() {
        return ResponseEntity.ok(deptService.findAll());
    }

    @GetMapping("/tree")
    public ResponseEntity<List<ComDept>> findTree() {
        return ResponseEntity.ok(deptService.findTree());
    }

    @GetMapping("/{deptno}")
    public ResponseEntity<ComDept> findByDeptno(@PathVariable Integer deptno) {
        return ResponseEntity.ok(deptService.findByDeptno(deptno));
    }

    @PostMapping
    public ResponseEntity<Void> create(@RequestBody ComDept dept) {
        deptService.create(dept);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{deptno}")
    public ResponseEntity<Void> update(@PathVariable Integer deptno, @RequestBody ComDept dept) {
        dept.setDeptno(deptno);
        deptService.update(dept);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{deptno}")
    public ResponseEntity<Void> delete(@PathVariable Integer deptno) {
        deptService.delete(deptno);
        return ResponseEntity.ok().build();
    }
}
