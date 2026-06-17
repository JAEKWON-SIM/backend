<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-06-05 | Updated: 2026-06-05 -->

# dto

## Purpose
API 요청·응답 전용 데이터 전송 객체. entity와 분리하여 password 같은 민감 필드 노출을 방지하고 페이지네이션 응답 구조를 표준화한다.

## Key Files

| File | Description |
|------|-------------|
| `PageResponse.java` | 페이지네이션 응답 래퍼 (content 목록 + totalCount + page 정보) |

## For AI Agents

### Working In This Directory
- 새 도메인의 요청/응답 형태가 entity와 다를 경우 이 디렉토리에 DTO 추가
- `PageResponse<T>` 를 목록 API 응답에 일관되게 사용

<!-- MANUAL: -->
