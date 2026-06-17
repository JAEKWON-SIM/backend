package com.example.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 로그인/로그아웃 감사 로그 (COM_LOGINOUT) */
@Mapper
public interface LoginLogMapper {
    void insert(@Param("userno") Integer userno, @Param("ltype") String ltype);
}
