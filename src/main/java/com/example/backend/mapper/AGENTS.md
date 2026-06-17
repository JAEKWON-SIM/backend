<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-06-05 | Updated: 2026-06-05 -->

# mapper

## Purpose
MyBatis DAO 인터페이스 계층. 각 인터페이스는 `resources/mapper/*.xml`의 SQL과 1:1 매핑된다.

## Key Files

| File | Description |
|------|-------------|
| `UserMapper.java` | 사용자 조회·삽입·수정·삭제 |
| `BoardMapper.java` | 게시글·댓글·첨부파일 CRUD |
| `BoardGroupMapper.java` | 게시판 그룹 CRUD |
| `CodeMapper.java` | 공통코드 CRUD |
| `DeptMapper.java` | 부서 트리 CRUD |
| `G2bMapper.java` | 나라장터 공고 저장·조회 |
| `MainMapper.java` | 통계 집계 쿼리 |
| `ScheduleMapper.java` | 일정·상세일정 CRUD |
| `SignMapper.java` | 전자결재 문서·결재선 CRUD |

## For AI Agents

### Working In This Directory
- 인터페이스에 `@Mapper` 어노테이션 필수
- 메서드 시그니처와 `resources/mapper/{Name}Mapper.xml`의 SQL id가 정확히 일치해야 함
- 파라미터가 여러 개면 `@Param("name")` 어노테이션 사용
- MyBatis snake_case → camelCase 자동 변환 활성화 (`map-underscore-to-camel-case: true`)

<!-- MANUAL: -->
