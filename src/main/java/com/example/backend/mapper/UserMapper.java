package com.example.backend.mapper;

import com.example.backend.entity.ComUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper {
    ComUser findByUserid(String userid);
    ComUser findByUserno(Integer userno);

    /** 아이디와 이메일이 모두 일치하는 활성 사용자를 조회한다 (비밀번호 찾기용) */
    ComUser findByUseridAndEmail(@Param("userid") String userid, @Param("email") String email);
    List<ComUser> findAll();
    List<ComUser> findByDeptno(Integer deptno);
    List<ComUser> searchUsers(@Param("keyword") String keyword, @Param("deptno") Integer deptno,
                              @Param("offset") int offset, @Param("limit") int limit);
    int countUsers(@Param("keyword") String keyword, @Param("deptno") Integer deptno);
    /**
     * 아이디·이메일 중복 여부를 단일 쿼리로 확인한다.
     * 반환 맵의 "userid" 키가 non-null이면 아이디 중복, "email" 키가 non-null이면 이메일 중복.
     */
    Map<String, Object> findDuplicateFields(@Param("userid") String userid, @Param("email") String email);
    void insert(ComUser user);
    void update(ComUser user);
    void updatePassword(@Param("userno") Integer userno, @Param("userpw") String userpw);
    void delete(Integer userno);
}
