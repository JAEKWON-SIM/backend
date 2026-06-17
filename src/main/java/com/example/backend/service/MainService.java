package com.example.backend.service;

import com.example.backend.entity.Board;
import com.example.backend.entity.BoardReply;
import com.example.backend.mapper.MainMapper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MainService {

    private final MainMapper mainMapper;

    public MainService(MainMapper mainMapper) {
        this.mainMapper = mainMapper;
    }

    public Map<String, Object> getDashboard() {
        Map<String, Object> result = new HashMap<>();
        result.put("recentNews", mainMapper.findRecentNews());
        result.put("notices", mainMapper.findNoticesTop5());
        result.put("timeline", mainMapper.findTimeline());
        return result;
    }
}
