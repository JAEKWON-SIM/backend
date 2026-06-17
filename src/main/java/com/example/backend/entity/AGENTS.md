<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-06-05 | Updated: 2026-06-05 -->

# entity

## Purpose
DB 테이블과 1:1 매핑되는 Java 클래스. MyBatis ResultMap의 대상 객체로 사용된다.

## Key Files

| File | Description |
|------|-------------|
| `ComUser.java` | 사용자 (id, username, email, password, role, deptId, createdAt) |
| `Board.java` | 게시글 (id, title, content, authorId, boardGroupId, createdAt) |
| `BoardFile.java` | 게시글 첨부파일 (id, boardId, originalName, storedName) |
| `BoardReply.java` | 게시글 댓글 (id, boardId, content, authorId) |
| `BoardGroup.java` | 게시판 그룹 (id, name, description) |
| `ComCode.java` | 공통코드 항목 (codeId, codeName, groupId) |
| `ComDept.java` | 부서 (id, deptName, parentId, sortOrder) |
| `G2b.java` | 나라장터 공고 (bidNo, title, orgName, deadline 등) |
| `Schedule.java` | 일정 (id, title, startDate, endDate, userId) |
| `ScheduleDetail.java` | 일정 상세 항목 (id, scheduleId, content, time) |
| `SignDoc.java` | 전자결재 문서 (id, title, content, status, authorId) |
| `SignDocType.java` | 결재 문서 양식 타입 |

## For AI Agents

### Working In This Directory
- Lombok `@Data` / `@Getter` / `@Setter` 사용 여부 확인 후 일관성 유지
- `password` 필드가 있는 entity는 API 응답 직렬화 시 반드시 제외 (`@JsonIgnore` 또는 DTO 분리)
- 새 컬럼 추가 시 `schema.sql`과 매퍼 XML도 함께 수정

<!-- MANUAL: -->
