package com.example.backend.service;

import com.example.backend.dto.PageResponse;
import com.example.backend.entity.Board;
import com.example.backend.entity.BoardFile;
import com.example.backend.entity.BoardReply;
import com.example.backend.mapper.BoardGroupMapper;
import com.example.backend.mapper.BoardMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class BoardService {

    private final BoardMapper boardMapper;
    private final BoardGroupMapper boardGroupMapper;

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    public BoardService(BoardMapper boardMapper, BoardGroupMapper boardGroupMapper) {
        this.boardMapper = boardMapper;
        this.boardGroupMapper = boardGroupMapper;
    }

    public PageResponse<Board> findAll(Integer bgno, String keyword, int page, int size) {
        int offset = (page - 1) * size;
        List<Board> list = boardMapper.findAll(bgno, keyword, offset, size);
        int total = boardMapper.countAll(bgno, keyword);
        return new PageResponse<>(list, total, page, size);
    }

    public List<Board> findNotices(Integer bgno) {
        return boardMapper.findNotices(bgno);
    }

    public Board findByBrdno(Integer brdno, Integer userno) {
        Board board = boardMapper.findByBrdno(brdno, userno);
        if (board != null) {
            board.setFiles(boardMapper.findFiles(brdno));
            board.setReplies(boardMapper.findReplies(brdno));
            boardMapper.upsertRead(brdno, userno);
        }
        return board;
    }

    public boolean checkAuth(Integer brdno, Integer userno) {
        return boardMapper.checkAuth(brdno, userno) != null;
    }

    public Board create(Board board, List<MultipartFile> files) throws IOException {
        boardMapper.insert(board);
        if (files != null) {
            for (MultipartFile file : files) {
                if (!file.isEmpty()) saveFile(board.getBrdno(), file);
            }
        }
        return board;
    }

    public void update(Board board, List<MultipartFile> files, List<Integer> deleteFilenos) throws IOException {
        boardMapper.update(board);
        if (deleteFilenos != null && !deleteFilenos.isEmpty()) {
            boardMapper.deleteFiles(board.getBrdno(), deleteFilenos);
        }
        if (files != null) {
            for (MultipartFile file : files) {
                if (!file.isEmpty()) saveFile(board.getBrdno(), file);
            }
        }
    }

    public void delete(Integer brdno, Integer userno) {
        boardMapper.delete(brdno, userno);
    }

    public void like(Integer brdno, Integer userno) {
        if (boardMapper.checkLike(brdno, userno)) return;
        boardMapper.insertLike(brdno, userno);
        boardMapper.incrementLike(brdno);
    }

    private void saveFile(Integer brdno, MultipartFile file) throws IOException {
        Path dir = Paths.get(uploadDir, "board");
        Files.createDirectories(dir);
        String realname = UUID.randomUUID() + "_" + file.getOriginalFilename();
        file.transferTo(dir.resolve(realname));
        BoardFile bf = new BoardFile();
        bf.setBrdno(brdno);
        bf.setFilename(file.getOriginalFilename());
        bf.setRealname(realname);
        bf.setFilesize(file.getSize());
        boardMapper.insertFile(bf);
    }

    // Replies
    public List<BoardReply> findReplies(Integer brdno) {
        return boardMapper.findReplies(brdno);
    }

    public BoardReply addReply(BoardReply reply) {
        // 현재 게시물의 댓글 중 가장 큰 순서값에 +1 해서 새 댓글 순서를 정한다
        int maxOrder = boardMapper.findReplies(reply.getBrdno()).stream()
                .mapToInt(BoardReply::getReorder).max().orElse(0) + 1;
        reply.setReorder(maxOrder);

        if (reply.getReparent() != null) {
            // 대댓글인 경우: 부모 댓글의 깊이 + 1 로 설정
            BoardReply parent = boardMapper.findReplyByReno(reply.getReparent());
            if (parent != null) {
                reply.setRedepth(parent.getRedepth() + 1);
            }
        }

        boardMapper.insertReply(reply); // DB가 RENO를 자동 생성하고 reply.reno 에 채워줌

        if (reply.getReparent() == null) {
            // 최상위 댓글은 자기 자신이 부모 → INSERT 후 생성된 RENO로 REPARENT 업데이트
            boardMapper.updateReplyParent(reply.getReno());
        }

        return reply;
    }

    public boolean checkReplyAuth(Integer reno, Integer userno) {
        return boardMapper.checkReplyAuth(reno, userno) != null;
    }

    public void updateReply(BoardReply reply) {
        boardMapper.updateReply(reply);
    }

    public void deleteReply(Integer reno) {
        boardMapper.deleteReply(reno);
    }
}
