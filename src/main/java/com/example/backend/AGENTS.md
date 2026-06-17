<!-- Parent: ../../../../../../AGENTS.md -->
<!-- Generated: 2026-06-05 | Updated: 2026-06-05 -->

# com.example.backend (Java 루트 패키지)

## Purpose
Spring Boot 애플리케이션의 전체 Java 소스. 레이어드 아키텍처(config → controller → service → mapper → entity)로 구성되며 각 도메인(사용자, 게시판, 전자결재, 일정, 나라장터 등)이 같은 구조를 따른다.

## Key Files

| File | Description |
|------|-------------|
| `BackendApplication.java` | Spring Boot 메인 클래스 (`@SpringBootApplication`) |

## Subdirectories

| Directory | Purpose |
|-----------|---------|
| `config/` | 인터셉터 등록, 초기 데이터 설정 (see `config/AGENTS.md`) |
| `controller/` | REST API 엔드포인트 (see `controller/AGENTS.md`) |
| `service/` | 비즈니스 로직 계층 (see `service/AGENTS.md`) |
| `mapper/` | MyBatis DAO 인터페이스 (see `mapper/AGENTS.md`) |
| `entity/` | DB 테이블 매핑 Java 클래스 (see `entity/AGENTS.md`) |
| `dto/` | 요청·응답 전용 데이터 객체 (see `dto/AGENTS.md`) |

## For AI Agents

### Working In This Directory
- 신규 도메인 추가 순서: `entity/` → `mapper/` 인터페이스 → `resources/mapper/*.xml` → `service/` → `controller/`
- 각 레이어는 바로 아래 레이어만 의존 (controller → service → mapper)

### Common Patterns
- `@RestController` + `@RequestMapping("/api/{domain}")` 패턴
- 서비스는 트랜잭션 단위로 분리, 매퍼는 MyBatis `@Mapper` 어노테이션

## Dependencies

### External
- Spring Boot 3.5, MyBatis, PostgreSQL JDBC

<!-- MANUAL: -->
