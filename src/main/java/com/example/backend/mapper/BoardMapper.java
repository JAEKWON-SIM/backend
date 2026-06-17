package com.example.backend.mapper;

import com.example.backend.entity.Board;
import com.example.backend.entity.BoardFile;
import com.example.backend.entity.BoardReply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BoardMapper {
    List<Board> findAll(@Param("bgno") Integer bgno, @Param("keyword") String keyword,
                        @Param("offset") int offset, @Param("limit") int limit);
    int countAll(@Param("bgno") Integer bgno, @Param("keyword") String keyword);
    List<Board> findNotices(@Param("bgno") Integer bgno);
    Board findByBrdno(@Param("brdno") Integer brdno, @Param("userno") Integer userno);
    String checkAuth(@Param("brdno") Integer brdno, @Param("userno") Integer userno);
    void insert(Board board);
    void update(Board board);
    void delete(@Param("brdno") Integer brdno, @Param("userno") Integer userno);
    void upsertRead(@Param("brdno") Integer brdno, @Param("userno") Integer userno);
    boolean checkLike(@Param("brdno") Integer brdno, @Param("userno") Integer userno);
    void insertLike(@Param("brdno") Integer brdno, @Param("userno") Integer userno);
    void incrementLike(Integer brdno);

    List<BoardFile> findFiles(Integer brdno);
    void insertFile(BoardFile file);
    void deleteFiles(@Param("brdno") Integer brdno, @Param("filenos") List<Integer> filenos);

    List<BoardReply> findReplies(Integer brdno);
    BoardReply findReplyByReno(Integer reno);
    String checkReplyAuth(@Param("reno") Integer reno, @Param("userno") Integer userno);
    void insertReply(BoardReply reply);
    // 최상위 댓글 삽입 후 REPARENT를 자기 자신으로 설정할 때 사용
    void updateReplyParent(@Param("reno") Integer reno);
    void updateReply(BoardReply reply);
    void deleteReply(Integer reno);
}
