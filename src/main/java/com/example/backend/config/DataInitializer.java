package com.example.backend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final JdbcTemplate jdbc;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public DataInitializer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        // 비밀번호가 BCrypt 형식이 아닌 사용자를 재해시
        try {
            List<Map<String, Object>> users = jdbc.queryForList("SELECT USERNO, USERPW FROM COM_USER");
            for (Map<String, Object> user : users) {
                String pw = (String) user.get("USERPW");
                if (pw != null && !pw.startsWith("$2a$") && !pw.startsWith("$2b$")) {
                    jdbc.update("UPDATE COM_USER SET USERPW = ? WHERE USERNO = ?",
                            passwordEncoder.encode("1234"), user.get("USERNO"));
                }
            }
        } catch (Exception e) {
            log.warn("COM_USER 테이블이 없거나 접근할 수 없습니다. 비밀번호 재해시를 건너뜁니다: {}", e.getMessage());
        }

        // RENO 컬럼에 자동 증가 시퀀스가 없으면 생성해서 붙인다
        // (DO $$ 블록은 Spring ScriptUtils가 세미콜론으로 잘라버려서 Java로 처리)
        try {
            List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT column_default IS NULL AND identity_generation IS NULL AS needs_seq" +
                "  FROM information_schema.columns" +
                " WHERE table_name = 'tbl_boardreply' AND column_name = 'reno'"
            );
            boolean needsSeq = !rows.isEmpty() && Boolean.TRUE.equals(rows.get(0).get("needs_seq"));
            if (needsSeq) {
                jdbc.execute("CREATE SEQUENCE IF NOT EXISTS tbl_boardreply_reno_seq");
                jdbc.execute(
                    "SELECT SETVAL('tbl_boardreply_reno_seq'," +
                    " COALESCE((SELECT MAX(RENO) FROM TBL_BOARDREPLY), 0) + 1, false)"
                );
                jdbc.execute(
                    "ALTER TABLE TBL_BOARDREPLY ALTER COLUMN RENO" +
                    " SET DEFAULT NEXTVAL('tbl_boardreply_reno_seq')"
                );
            }
        } catch (Exception e) {
            log.warn("TBL_BOARDREPLY 시퀀스 초기화를 건너뜁니다: {}", e.getMessage());
        }
    }
}
