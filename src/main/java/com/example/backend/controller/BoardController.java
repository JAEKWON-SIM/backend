package com.example.backend.controller;

import com.example.backend.dto.PageResponse;
import com.example.backend.entity.Board;
import com.example.backend.entity.BoardReply;
import com.example.backend.entity.ComUser;
import com.example.backend.service.BoardService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/board")
public class BoardController {

    private final BoardService boardService;

    public BoardController(BoardService boardService) {
        this.boardService = boardService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<Board>> findAll(
            @RequestParam(required = false) Integer bgno,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(boardService.findAll(bgno, keyword, page, size));
    }

    @GetMapping("/notices")
    public ResponseEntity<List<Board>> findNotices(@RequestParam(required = false) Integer bgno) {
        return ResponseEntity.ok(boardService.findNotices(bgno));
    }

    @GetMapping("/{brdno}")
    public ResponseEntity<Board> findByBrdno(@PathVariable Integer brdno, HttpSession session) {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        Integer userno = user != null ? user.getUserno() : 0;
        Board board = boardService.findByBrdno(brdno, userno);
        if (board == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(board);
    }

    @PostMapping
    public ResponseEntity<Board> create(
            @RequestPart("board") Board board,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            HttpSession session) throws Exception {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        board.setUserno(user.getUserno());
        return ResponseEntity.ok(boardService.create(board, files));
    }

    @PutMapping("/{brdno}")
    public ResponseEntity<Void> update(
            @PathVariable Integer brdno,
            @RequestPart("board") Board board,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @RequestPart(value = "deleteFilenos", required = false) List<Integer> deleteFilenos,
            HttpSession session) throws Exception {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        if (!boardService.checkAuth(brdno, user.getUserno())) {
            return ResponseEntity.status(403).build();
        }
        board.setBrdno(brdno);
        board.setUserno(user.getUserno());
        boardService.update(board, files, deleteFilenos);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{brdno}")
    public ResponseEntity<Void> delete(@PathVariable Integer brdno, HttpSession session) {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        if (!boardService.checkAuth(brdno, user.getUserno())) {
            return ResponseEntity.status(403).build();
        }
        boardService.delete(brdno, user.getUserno());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{brdno}/like")
    public ResponseEntity<Void> like(@PathVariable Integer brdno, HttpSession session) {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        boardService.like(brdno, user.getUserno());
        return ResponseEntity.ok().build();
    }

    // Replies
    @PostMapping("/{brdno}/replies")
    public ResponseEntity<BoardReply> addReply(@PathVariable Integer brdno,
                                               @RequestBody BoardReply reply,
                                               HttpSession session) {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        reply.setBrdno(brdno);
        reply.setUserno(user.getUserno());
        return ResponseEntity.ok(boardService.addReply(reply));
    }

    @PutMapping("/replies/{reno}")
    public ResponseEntity<Void> updateReply(@PathVariable Integer reno,
                                            @RequestBody BoardReply reply,
                                            HttpSession session) {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        if (!boardService.checkReplyAuth(reno, user.getUserno())) {
            return ResponseEntity.status(403).build();
        }
        reply.setReno(reno);
        reply.setUserno(user.getUserno());
        boardService.updateReply(reply);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/replies/{reno}")
    public ResponseEntity<Void> deleteReply(@PathVariable Integer reno, HttpSession session) {
        ComUser user = (ComUser) session.getAttribute("loginUser");
        if (!boardService.checkReplyAuth(reno, user.getUserno())) {
            return ResponseEntity.status(403).build();
        }
        boardService.deleteReply(reno);
        return ResponseEntity.ok().build();
    }
}
