package com.example.backend.mapper;

import com.example.backend.entity.ComCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CodeMapper {
    List<ComCode> findAll(@Param("keyword") String keyword,
                          @Param("offset") int offset, @Param("limit") int limit);
    int countAll(@Param("keyword") String keyword);
    List<ComCode> findByClassno(Integer classno);
    ComCode findOne(@Param("classno") Integer classno, @Param("codecd") String codecd);
    void insert(ComCode code);
    void update(ComCode code);
    void delete(@Param("classno") Integer classno, @Param("codecd") String codecd);
}
