package com.example.backend.config;

import com.example.backend.entity.ComUser;
import com.example.backend.mapper.UserMapper;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements ApplicationRunner {

    private final UserMapper userMapper;
    private final JdbcTemplate jdbc;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public DataInitializer(UserMapper userMapper, JdbcTemplate jdbc) {
        this.userMapper = userMapper;
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        // 비밀번호가 BCrypt 형식이 아닌 사용자를 재해시
        List<ComUser> users = userMapper.findAll();
        for (ComUser user : users) {
            String pw = user.getUserpw();
            if (pw != null && !pw.startsWith("$2a$") && !pw.startsWith("$2b$")) {
                userMapper.updatePassword(user.getUserno(), passwordEncoder.encode("1234"));
            }
        }

        // RENO 컬럼에 자동 증가 시퀀스가 없으면 생성해서 붙인다
        // (DO $$ 블록은 Spring ScriptUtils가 세미콜론으로 잘라버려서 Java로 처리)
        Boolean needsSeq = jdbc.queryForObject(
            "SELECT column_default IS NULL AND identity_generation IS NULL" +
            "  FROM information_schema.columns" +
            " WHERE table_name = 'tbl_boardreply' AND column_name = 'reno'",
            Boolean.class
        );
        if (Boolean.TRUE.equals(needsSeq)) {
            // 시퀀스 생성
            jdbc.execute("CREATE SEQUENCE IF NOT EXISTS tbl_boardreply_reno_seq");
            // 기존 최대값 다음부터 시작해서 중복 방지
            jdbc.execute(
                "SELECT SETVAL('tbl_boardreply_reno_seq'," +
                " COALESCE((SELECT MAX(RENO) FROM TBL_BOARDREPLY), 0) + 1, false)"
            );
            // RENO 컬럼에 시퀀스를 기본값으로 설정
            jdbc.execute(
                "ALTER TABLE TBL_BOARDREPLY ALTER COLUMN RENO" +
                " SET DEFAULT NEXTVAL('tbl_boardreply_reno_seq')"
            );
        }
    }
}
