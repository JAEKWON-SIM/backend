<!-- Parent: ../AGENTS.md -->
<!-- Generated: 2026-06-05 | Updated: 2026-06-05 -->

# mapper (XML)

## Purpose
MyBatis SQL 매퍼 XML 파일. `mapper/` Java 인터페이스의 메서드와 1:1 매핑되는 SQL 쿼리를 정의한다.

## Key Files

| File | Description |
|------|-------------|
| `UserMapper.xml` | 사용자 조회·삽입·수정·삭제 SQL |
| `BoardMapper.xml` | 게시글·댓글·첨부파일 SQL |
| `BoardGroupMapper.xml` | 게시판 그룹 SQL |
| `CodeMapper.xml` | 공통코드 SQL |
| `DeptMapper.xml` | 부서 트리 SQL |
| `G2bMapper.xml` | 나라장터 공고 SQL |
| `MainMapper.xml` | 대시보드 통계 집계 SQL |
| `ScheduleMapper.xml` | 일정·상세일정 SQL |
| `SignMapper.xml` | 전자결재 문서·결재선 SQL |

## For AI Agents

### Working In This Directory
- `namespace`는 대응하는 Java Mapper 인터페이스 전체 경로와 정확히 일치해야 함
- `id`는 Mapper 인터페이스의 메서드명과 일치
- `resultType` / `resultMap`은 entity 클래스 전체 경로 또는 별칭 사용
- 동적 SQL은 `<if>`, `<where>`, `<foreach>` 태그 활용

### Common Patterns
```xml
<mapper namespace="com.example.backend.mapper.XxxMapper">
  <select id="findAll" resultType="com.example.backend.entity.Xxx">
    SELECT * FROM xxx WHERE 1=1
    <if test="keyword != null">AND name LIKE '%'||#{keyword}||'%'</if>
  </select>
</mapper>
```

<!-- MANUAL: -->
