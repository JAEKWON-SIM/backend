package com.example.backend.service;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 비밀번호 재설정 임시 토큰 저장소.
 * <p>
 * 본인 확인(아이디+이메일) 성공 시 UUID 기반 토큰을 발급하고,
 * 비밀번호 재설정 시 해당 토큰을 검증한 뒤 일회성으로 소비한다.
 * 토큰은 서버 메모리(ConcurrentHashMap)에 저장되며 5분 후 만료된다.
 * </p>
 */
@Component
public class PasswordResetTokenStore {

    /** 토큰 만료 시간: 5분 (초 단위) */
    private static final long TOKEN_EXPIRY_SECONDS = 5 * 60;

    /** 토큰 → 토큰 정보(사용자 번호 + 만료 시각) 매핑 */
    private final Map<String, TokenInfo> tokenMap = new ConcurrentHashMap<>();

    /**
     * 비밀번호 재설정용 토큰을 생성한다.
     *
     * @param userno 본인 확인이 완료된 사용자 번호
     * @return 생성된 UUID 토큰 문자열
     */
    public String createToken(Integer userno) {
        // 만료된 토큰을 먼저 정리하여 메모리 누수 방지
        cleanupExpiredTokens();

        String token = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now().plusSeconds(TOKEN_EXPIRY_SECONDS);
        tokenMap.put(token, new TokenInfo(userno, expiresAt));
        return token;
    }

    /**
     * 토큰을 검증하고 일회성으로 소비한다.
     * <p>
     * 유효한 토큰이면 해당 사용자 번호를 반환하고 토큰을 즉시 삭제한다.
     * 만료되었거나 존재하지 않는 토큰이면 null을 반환한다.
     * </p>
     *
     * @param token 검증할 토큰 문자열
     * @return 토큰에 연결된 사용자 번호 (유효하지 않으면 null)
     */
    public Integer validateAndConsume(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }

        // 토큰을 꺼내면서 동시에 삭제 (일회성 보장)
        TokenInfo info = tokenMap.remove(token);
        if (info == null) {
            return null;
        }

        // 만료 여부 확인
        if (Instant.now().isAfter(info.expiresAt)) {
            return null;
        }

        return info.userno;
    }

    /**
     * 만료된 토큰을 저장소에서 일괄 제거한다.
     * 토큰 생성 시점에 호출되어 메모리 누수를 방지한다.
     */
    private void cleanupExpiredTokens() {
        Instant now = Instant.now();
        tokenMap.entrySet().removeIf(entry -> now.isAfter(entry.getValue().expiresAt));
    }

    /**
     * 토큰에 연결된 사용자 번호와 만료 시각을 담는 내부 레코드.
     */
    private record TokenInfo(Integer userno, Instant expiresAt) {
    }
}
