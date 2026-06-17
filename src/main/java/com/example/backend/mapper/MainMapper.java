package com.example.backend.mapper;

import com.example.backend.entity.Board;
import com.example.backend.entity.BoardReply;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MainMapper {
    List<Board> findRecentNews();
    List<Board> findNoticesTop5();
    List<BoardReply> findTimeline();
}
