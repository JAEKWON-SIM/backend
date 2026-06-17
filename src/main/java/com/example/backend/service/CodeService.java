package com.example.backend.service;

import com.example.backend.dto.PageResponse;
import com.example.backend.entity.ComCode;
import com.example.backend.mapper.CodeMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CodeService {

    private final CodeMapper codeMapper;

    public CodeService(CodeMapper codeMapper) {
        this.codeMapper = codeMapper;
    }

    public PageResponse<ComCode> findAll(String keyword, int page, int size) {
        int offset = (page - 1) * size;
        List<ComCode> list = codeMapper.findAll(keyword, offset, size);
        int total = codeMapper.countAll(keyword);
        return new PageResponse<>(list, total, page, size);
    }

    public List<ComCode> findByClassno(Integer classno) {
        return codeMapper.findByClassno(classno);
    }

    public ComCode findOne(Integer classno, String codecd) {
        return codeMapper.findOne(classno, codecd);
    }

    public void create(ComCode code) {
        codeMapper.insert(code);
    }

    public void update(ComCode code) {
        codeMapper.update(code);
    }

    public void delete(Integer classno, String codecd) {
        codeMapper.delete(classno, codecd);
    }
}
