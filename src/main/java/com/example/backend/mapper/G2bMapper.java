package com.example.backend.mapper;

import com.example.backend.entity.G2b;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface G2bMapper {
    int countByBidntceno(@Param("bidntceno") String bidntceno);
    void insert(G2b g2b);
}
