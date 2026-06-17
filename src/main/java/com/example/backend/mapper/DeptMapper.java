package com.example.backend.mapper;

import com.example.backend.entity.ComDept;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DeptMapper {
    List<ComDept> findAll();
    ComDept findByDeptno(Integer deptno);
    void insert(ComDept dept);
    void update(ComDept dept);
    void delete(Integer deptno);
}
