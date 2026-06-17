package com.example.backend.mapper;

import com.example.backend.entity.BoardGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BoardGroupMapper {
    List<BoardGroup> findAll();
    BoardGroup findByBgno(Integer bgno);
    void insert(BoardGroup group);
    void update(BoardGroup group);
    void delete(Integer bgno);
}
