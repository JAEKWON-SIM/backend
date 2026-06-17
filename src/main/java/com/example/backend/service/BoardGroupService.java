package com.example.backend.service;

import com.example.backend.entity.BoardGroup;
import com.example.backend.mapper.BoardGroupMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BoardGroupService {

    private final BoardGroupMapper boardGroupMapper;

    public BoardGroupService(BoardGroupMapper boardGroupMapper) {
        this.boardGroupMapper = boardGroupMapper;
    }

    public List<BoardGroup> findAll() {
        return boardGroupMapper.findAll();
    }

    public List<BoardGroup> findTree() {
        List<BoardGroup> flat = boardGroupMapper.findAll();
        Map<Integer, BoardGroup> map = flat.stream().collect(Collectors.toMap(BoardGroup::getBgno, g -> g));
        List<BoardGroup> roots = new ArrayList<>();
        for (BoardGroup g : flat) {
            if (g.getBgparent() == null || g.getBgparent() == 0) {
                roots.add(g);
            } else {
                BoardGroup parent = map.get(g.getBgparent());
                if (parent != null) {
                    if (parent.getChildren() == null) parent.setChildren(new ArrayList<>());
                    parent.getChildren().add(g);
                }
            }
        }
        return roots;
    }

    public BoardGroup findByBgno(Integer bgno) {
        return boardGroupMapper.findByBgno(bgno);
    }

    public void create(BoardGroup group) {
        boardGroupMapper.insert(group);
    }

    public void update(BoardGroup group) {
        boardGroupMapper.update(group);
    }

    public void delete(Integer bgno) {
        boardGroupMapper.delete(bgno);
    }
}
