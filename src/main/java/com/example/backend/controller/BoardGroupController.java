package com.example.backend.controller;

import com.example.backend.entity.BoardGroup;
import com.example.backend.service.BoardGroupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boardgroup")
public class BoardGroupController {

    private final BoardGroupService boardGroupService;

    public BoardGroupController(BoardGroupService boardGroupService) {
        this.boardGroupService = boardGroupService;
    }

    @GetMapping
    public ResponseEntity<List<BoardGroup>> findAll() {
        return ResponseEntity.ok(boardGroupService.findAll());
    }

    @GetMapping("/tree")
    public ResponseEntity<List<BoardGroup>> findTree() {
        return ResponseEntity.ok(boardGroupService.findTree());
    }

    @GetMapping("/{bgno}")
    public ResponseEntity<BoardGroup> findByBgno(@PathVariable Integer bgno) {
        return ResponseEntity.ok(boardGroupService.findByBgno(bgno));
    }

    @PostMapping
    public ResponseEntity<Void> create(@RequestBody BoardGroup group) {
        boardGroupService.create(group);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{bgno}")
    public ResponseEntity<Void> update(@PathVariable Integer bgno, @RequestBody BoardGroup group) {
        group.setBgno(bgno);
        boardGroupService.update(group);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{bgno}")
    public ResponseEntity<Void> delete(@PathVariable Integer bgno) {
        boardGroupService.delete(bgno);
        return ResponseEntity.ok().build();
    }
}
