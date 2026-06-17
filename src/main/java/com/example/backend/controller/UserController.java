package com.example.backend.controller;

import com.example.backend.dto.PageResponse;
import com.example.backend.entity.ComUser;
import com.example.backend.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<PageResponse<ComUser>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer deptno,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(userService.search(keyword, deptno, page, size));
    }

    @GetMapping("/all")
    public ResponseEntity<List<ComUser>> findAll() {
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/dept/{deptno}")
    public ResponseEntity<List<ComUser>> findByDeptno(@PathVariable Integer deptno) {
        return ResponseEntity.ok(userService.findByDeptno(deptno));
    }

    @GetMapping("/{userno}")
    public ResponseEntity<ComUser> findByUserno(@PathVariable Integer userno) {
        return ResponseEntity.ok(userService.findByUserno(userno));
    }

    @GetMapping("/check-userid")
    public ResponseEntity<Map<String, Boolean>> checkUserid(@RequestParam String userid) {
        return ResponseEntity.ok(Map.of("duplicate", userService.isDuplicateUserid(userid)));
    }

    @PostMapping
    public ResponseEntity<Void> create(@RequestBody ComUser user) {
        userService.create(user);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{userno}")
    public ResponseEntity<Void> update(@PathVariable Integer userno, @RequestBody ComUser user) {
        user.setUserno(userno);
        userService.update(user);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{userno}/password")
    public ResponseEntity<Void> updatePassword(@PathVariable Integer userno,
                                               @RequestBody Map<String, String> body,
                                               HttpSession session) {
        ComUser loginUser = (ComUser) session.getAttribute("loginUser");
        if (loginUser == null || (!loginUser.getUserno().equals(userno)
                && !"A".equals(loginUser.getUserrole()))) {
            return ResponseEntity.status(403).build();
        }
        userService.updatePassword(userno, body.get("userpw"));
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{userno}")
    public ResponseEntity<Void> delete(@PathVariable Integer userno) {
        userService.delete(userno);
        return ResponseEntity.ok().build();
    }
}
