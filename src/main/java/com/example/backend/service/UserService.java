package com.example.backend.service;

import com.example.backend.dto.PageResponse;
import com.example.backend.entity.ComUser;
import com.example.backend.mapper.UserMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public ComUser login(String userid, String rawPassword) {
        ComUser user = userMapper.findByUserid(userid);
        if (user == null || !passwordEncoder.matches(rawPassword, user.getUserpw())) {
            return null;
        }
        return user;
    }

    public ComUser findByUserno(Integer userno) {
        return userMapper.findByUserno(userno);
    }

    /**
     * 아이디와 이메일이 모두 일치하는 사용자를 조회한다.
     * 비밀번호 찾기 기능의 본인 확인 단계에서 사용된다.
     *
     * @param userid 사용자 아이디
     * @param email  사용자 이메일
     * @return 일치하는 사용자 (없으면 null)
     */
    public ComUser findByUseridAndEmail(String userid, String email) {
        return userMapper.findByUseridAndEmail(userid, email);
    }

    public List<ComUser> findAll() {
        return userMapper.findAll();
    }

    public List<ComUser> findByDeptno(Integer deptno) {
        return userMapper.findByDeptno(deptno);
    }

    public PageResponse<ComUser> search(String keyword, Integer deptno, int page, int size) {
        int offset = (page - 1) * size;
        List<ComUser> list = userMapper.searchUsers(keyword, deptno, offset, size);
        int total = userMapper.countUsers(keyword, deptno);
        return new PageResponse<>(list, total, page, size);
    }

    /**
     * 아이디 중복 여부만 확인한다 (회원가입 폼의 실시간 아이디 체크용).
     * 삭제된 사용자라도 USERID는 DB UNIQUE 제약으로 재사용이 막혀 있으므로,
     * DELETEFLAG로 거르지 않는 {@code findDuplicateFields} 쿼리를 그대로 재사용한다.
     *
     * @param userid 확인할 아이디
     * @return 이미 사용 중이면 true
     */
    public boolean isDuplicateUserid(String userid) {
        Map<String, Object> row = userMapper.findDuplicateFields(userid, "");
        return row != null && row.get("userid") != null;
    }

    /**
     * 아이디·이메일 중복 여부를 단일 DB 쿼리로 확인한다.
     * 두 번의 왕복 대신 한 번의 쿼리로 처리하여 성능을 개선하고
     * TOCTOU 경쟁 조건 노출 시간을 최소화한다.
     *
     * @param userid 확인할 아이디
     * @param email  확인할 이메일
     * @return 아이디·이메일 각각의 중복 여부를 담은 결과 객체
     */
    public DuplicateCheckResult checkDuplicate(String userid, String email) {
        Map<String, Object> row = userMapper.findDuplicateFields(userid, email);
        boolean useridExists = row != null && row.get("userid") != null;
        boolean emailExists  = row != null && row.get("email")  != null;
        return new DuplicateCheckResult(useridExists, emailExists);
    }

    /**
     * 아이디·이메일 중복 검사 결과를 담는 불변 레코드.
     *
     * @param useridExists 아이디가 이미 존재하면 true
     * @param emailExists  이메일이 이미 존재하면 true
     */
    public record DuplicateCheckResult(boolean useridExists, boolean emailExists) {}

    public void create(ComUser user) {
        user.setUserpw(passwordEncoder.encode(user.getUserpw()));
        userMapper.insert(user);
    }

    public void update(ComUser user) {
        userMapper.update(user);
    }

    public void updatePassword(Integer userno, String rawPassword) {
        userMapper.updatePassword(userno, passwordEncoder.encode(rawPassword));
    }

    public void delete(Integer userno) {
        userMapper.delete(userno);
    }
}
