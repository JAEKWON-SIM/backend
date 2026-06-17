<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-06-05 | Updated: 2026-06-05 -->

# config

## Purpose
Spring Boot 설정 클래스. 인터셉터 등록, 초기 데이터 적재, CORS 등 애플리케이션 전역 설정을 관리한다.

## Key Files

| File | Description |
|------|-------------|
| `AuthInterceptor.java` | 세션 기반 인증 인터셉터 (`loginUser` 세션 키 확인) |
| `WebConfig.java` | `AuthInterceptor`를 `/api/users/**` 경로에 등록, CORS 설정 |
| `DataInitializer.java` | 애플리케이션 시작 시 초기 데이터(관리자 계정 등) 삽입 |

## For AI Agents

### Working In This Directory
- 새 인증 보호 경로 추가 시 `WebConfig.java`의 `addInterceptors()` 수정
- `AuthInterceptor`는 세션에 `"loginUser"` 키가 없으면 HTTP 401 반환
- `DataInitializer`는 `CommandLineRunner` 구현 — 중복 삽입 방지 로직 포함

<!-- MANUAL: -->
