package com.example.backend.controller;

import com.example.backend.dto.RegisterRequest;
import com.example.backend.entity.ComUser;
import com.example.backend.mapper.LoginLogMapper;
import com.example.backend.service.PasswordResetTokenStore;
import com.example.backend.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 인증 관련 API 컨트롤러.
 * 로그인, 로그아웃, 세션 확인, 비밀번호 찾기(재설정) 기능을 제공한다.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String SESSION_KEY = "loginUser";

    private final UserService userService;
    private final PasswordResetTokenStore tokenStore;
    private final LoginLogMapper loginLogMapper;

    public AuthController(UserService userService, PasswordResetTokenStore tokenStore, LoginLogMapper loginLogMapper) {
        this.userService = userService;
        this.tokenStore = tokenStore;
        this.loginLogMapper = loginLogMapper;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body, HttpSession session) {
        ComUser user = userService.login(body.get("userid"), body.get("userpw"));
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("message", "아이디 또는 비밀번호가 올바르지 않습니다."));
        }
        // @JsonIgnore로 직렬화는 이미 차단되어 있으나, 세션에 평문/해시 비밀번호가
        // 남지 않도록 방어적으로 null 처리한다 (defense-in-depth).
        user.setUserpw(null);
        session.setAttribute(SESSION_KEY, user);
        try { loginLogMapper.insert(user.getUserno(), "I"); } catch (Exception ignored) {}
        return ResponseEntity.ok(user);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        ComUser user = (ComUser) session.getAttribute(SESSION_KEY);
        session.invalidate();
        if (user != null) {
            try { loginLogMapper.insert(user.getUserno(), "O"); } catch (Exception ignored) {}
        }
        return ResponseEntity.ok(Map.of("message", "로그아웃 되었습니다."));
    }

    /**
     * 회원가입 엔드포인트.
     * 입력값 검증은 RegisterRequest DTO의 Jakarta 어노테이션이 처리한다.
     * 아이디·이메일 중복 여부는 단일 DB 쿼리로 한 번에 확인한다.
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        String userid = req.getUserid().trim();
        String email  = req.getEmail().trim();

        // 아이디·이메일 중복 여부를 단일 쿼리로 확인하여 DB 왕복을 줄인다
        UserService.DuplicateCheckResult dup = userService.checkDuplicate(userid, email);
        if (dup.useridExists()) {
            return ResponseEntity.status(409).body(Map.of("message", "이미 사용 중인 아이디입니다."));
        }
        if (dup.emailExists()) {
            return ResponseEntity.status(409).body(Map.of("message", "이미 사용 중인 이메일입니다."));
        }

        // 사용자 생성 (BCrypt 해싱은 UserService 내부에서 처리)
        ComUser newUser = new ComUser();
        newUser.setUserid(userid);
        newUser.setEmail(email);
        newUser.setUserpw(req.getUserpw());
        newUser.setUserrole("U");
        userService.create(newUser);
        return ResponseEntity.status(201).body(Map.of("message", "회원가입이 완료되었습니다."));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        ComUser user = (ComUser) session.getAttribute(SESSION_KEY);
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("message", "로그인이 필요합니다."));
        }
        return ResponseEntity.ok(user);
    }

    /**
     * 비밀번호 찾기 1단계 — 본인 확인.
     * 아이디와 이메일이 모두 일치하는 사용자가 있으면 임시 토큰을 발급한다.
     * 보안을 위해 아이디/이메일 불일치 시 어느 쪽이 틀렸는지 알려주지 않는다.
     *
     * @param body userid(아이디), email(이메일)을 담은 요청 본문
     * @return 성공 시 resetToken 포함 응답, 실패 시 통합 에러 메시지
     */
    @PostMapping("/forgot-password/verify")
    public ResponseEntity<?> verifyForPasswordReset(@RequestBody Map<String, String> body) {
        String userid = body.get("userid");
        String email = body.get("email");

        // 입력값 검증: 빈 값 방지
        if (userid == null || userid.isBlank() || email == null || email.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "아이디와 이메일을 모두 입력해주세요."));
        }

        // 아이디+이메일 일치 여부 확인
        ComUser user = userService.findByUseridAndEmail(userid.trim(), email.trim());
        if (user == null) {
            // 보안: 사용자 존재 여부를 노출하지 않는 통합 메시지
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "아이디 또는 이메일이 일치하지 않습니다."));
        }

        // 임시 토큰 발급 (5분 만료, 일회성)
        String resetToken = tokenStore.createToken(user.getUserno());
        return ResponseEntity.ok(Map.of(
                "resetToken", resetToken,
                "message", "본인 확인이 완료되었습니다."
        ));
    }

    /**
     * 비밀번호 찾기 2단계 — 비밀번호 재설정.
     * 1단계에서 발급받은 토큰과 새 비밀번호를 받아 비밀번호를 변경한다.
     * 토큰은 일회성이므로 한 번 사용되면 재사용할 수 없다.
     *
     * @param body resetToken(토큰), newPassword(새 비밀번호)를 담은 요청 본문
     * @return 성공/실패 메시지
     */
    @PostMapping("/forgot-password/reset")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        String resetToken = body.get("resetToken");
        String newPassword = body.get("newPassword");

        // 입력값 검증: 토큰 존재 여부
        if (resetToken == null || resetToken.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "인증이 만료되었습니다. 처음부터 다시 시도해주세요."));
        }

        // 입력값 검증: 비밀번호 정책 (최소 4자)
        if (newPassword == null || newPassword.length() < 4) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "비밀번호는 4자 이상이어야 합니다."));
        }

        // 토큰 검증 및 일회성 소비
        Integer userno = tokenStore.validateAndConsume(resetToken);
        if (userno == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "인증이 만료되었습니다. 처음부터 다시 시도해주세요."));
        }

        // 비밀번호 변경 (BCrypt 해싱은 UserService 내부에서 처리)
        userService.updatePassword(userno, newPassword);
        return ResponseEntity.ok(Map.of("message", "비밀번호가 변경되었습니다."));
    }
}
