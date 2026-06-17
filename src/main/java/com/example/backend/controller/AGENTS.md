<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-06-05 | Updated: 2026-06-05 -->

# controller

## Purpose
REST API 엔드포인트 계층. 각 도메인별 컨트롤러가 요청을 받아 서비스로 위임하고 HTTP 응답을 반환한다.

## Key Files

| File | Description |
|------|-------------|
| `AuthController.java` | 로그인·로그아웃·회원가입·세션 확인 (`/api/auth/*`) |
| `UserController.java` | 사용자 CRUD, 비밀번호 변경 (`/api/users/*`) |
| `BoardController.java` | 게시글·댓글·파일 첨부 CRUD (`/api/board/*`) |
| `BoardGroupController.java` | 게시판 그룹 관리 (`/api/board-groups/*`) |
| `CodeController.java` | 공통코드 관리 (`/api/codes/*`) |
| `DeptController.java` | 부서 트리 관리 (`/api/depts/*`) |
| `G2bController.java` | 나라장터 공고 조회 (`/api/g2b/*`) |
| `MainController.java` | 대시보드 통계 (`/api/main/*`) |
| `ScheduleController.java` | 일정 CRUD (`/api/schedules/*`) |
| `SignController.java` | 전자결재 문서 관리 (`/api/signs/*`) |

## For AI Agents

### Working In This Directory
- 컨트롤러는 비즈니스 로직 없음 — 유효성 검사 후 서비스 위임만 담당
- 파일 업로드는 `MultipartFile` 파라미터로 수신
- 세션에서 현재 사용자 조회: `HttpSession.getAttribute("loginUser")`
- HTTP 상태 코드: 200(OK), 201(Created), 400(Bad Request), 401(Unauthorized), 409(Conflict)

### Common Patterns
```java
@RestController
@RequestMapping("/api/{domain}")
@RequiredArgsConstructor
public class XxxController {
    private final XxxService xxxService;
}
```

<!-- MANUAL: -->
