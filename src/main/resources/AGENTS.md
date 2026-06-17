<!-- Parent: ../../../AGENTS.md -->
<!-- Generated: 2026-06-05 | Updated: 2026-06-05 -->

# resources

## Purpose
Spring Boot 백엔드의 설정 파일 및 MyBatis SQL 매퍼 XML 저장소.

## Key Files

| File | Description |
|------|-------------|
| `application.yml` | 서버 포트(8080), DB 연결, MyBatis 설정, 로깅 레벨 |
| `schema.sql` | 애플리케이션 시작 시 자동 실행되는 DDL (users 테이블 등) |

## Subdirectories

| Directory | Purpose |
|-----------|---------|
| `mapper/` | MyBatis XML SQL 매퍼 파일 모음 (see `mapper/AGENTS.md`) |

## For AI Agents

### Working In This Directory
- `application.yml`의 DB 설정은 환경변수(`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`)로 오버라이드 가능
- `schema.sql`은 `spring.sql.init.mode: always` 설정에 따라 매 시작 시 실행됨 — 멱등성 보장 필요 (`CREATE TABLE IF NOT EXISTS`)
- 새 도메인 추가 시 `mapper/` 에 `{Domain}Mapper.xml` 파일 생성

<!-- MANUAL: -->
