<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-06-05 | Updated: 2026-06-05 -->

# backend

## Purpose
Spring Boot 3.5 + MyBatis + PostgreSQL 기반 REST API 서버. 포트 8080에서 실행되며 `/api/auth/*` (인증), `/api/users/*` (사용자), `/api/board/*` (게시판), `/api/sign/*` (전자결재), `/api/schedule/*` (일정), `/api/g2b/*` (나라장터) 등의 엔드포인트를 제공한다.

## Key Files

| File | Description |
|------|-------------|
| `pom.xml` | Maven 의존성 및 빌드 설정 |
| `src/main/resources/application.yml` | 서버 포트, DB 연결, MyBatis 설정 |
| `src/main/resources/schema.sql` | DB 스키마 자동 초기화 |

## Subdirectories

| Directory | Purpose |
|-----------|---------|
| `src/main/java/com/example/backend/` | 전체 Java 소스 (see 하위 AGENTS.md) |
| `src/main/resources/mapper/` | MyBatis XML SQL 매퍼 |
| `src/test/` | JUnit 테스트 |
| `uploads/` | 업로드된 파일 저장소 (board/ 하위) |

## For AI Agents

### Working In This Directory
- `mvn spring-boot:run` 으로 서버 시작
- 환경변수: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` (미설정 시 application.yml 기본값 사용)
- 새 도메인 추가 순서: entity → mapper 인터페이스 → mapper XML → service → controller

### Testing Requirements
- `mvn test` — JUnit 단위 테스트
- 통합 테스트는 PostgreSQL 실제 DB 연결 필요

### Common Patterns
- HTTP 401: 미인증, 409: username/email 중복
- `AuthInterceptor`가 `/api/users/**` 전체를 세션 체크로 보호
- MyBatis: snake_case ↔ camelCase 자동 변환 활성화

## Dependencies

### Internal
- `src/main/resources/schema.sql` — 테이블 정의
- `src/main/resources/mapper/*.xml` — SQL 쿼리

### External
- Spring Boot 3.5, MyBatis, PostgreSQL
- BCrypt (비밀번호 해싱)

<!-- MANUAL: -->
