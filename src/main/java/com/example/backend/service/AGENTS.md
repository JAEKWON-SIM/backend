<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-06-05 | Updated: 2026-06-05 -->

# service

## Purpose
비즈니스 로직 계층. 트랜잭션 관리, 비밀번호 해싱, 도메인 규칙 검증을 담당하며 Mapper를 통해 DB와 통신한다.

## Key Files

| File | Description |
|------|-------------|
| `UserService.java` | 사용자 CRUD, BCrypt 비밀번호 해싱·검증 |
| `BoardService.java` | 게시글·댓글 CRUD, 파일 저장·삭제 |
| `BoardGroupService.java` | 게시판 그룹 CRUD |
| `CodeService.java` | 공통코드 그룹·항목 관리 |
| `DeptService.java` | 부서 트리 구조 관리 |
| `G2bService.java` | 나라장터 외부 API 호출 및 데이터 가공 |
| `MainService.java` | 대시보드 통계 집계 |
| `ScheduleService.java` | 일정·상세일정 CRUD |
| `SignService.java` | 전자결재 기안·결재·반려 처리 |
| `PasswordResetTokenStore.java` | 비밀번호 재설정 토큰 인메모리 저장소 |

## For AI Agents

### Working In This Directory
- `@Transactional` 어노테이션으로 DB 작업 원자성 보장
- 비밀번호는 `BCryptPasswordEncoder`로 해싱 — API 응답 객체에서 password 필드 제거 필수
- 409 Conflict: username/email 중복 체크는 서비스 레이어에서 수행

<!-- MANUAL: -->
