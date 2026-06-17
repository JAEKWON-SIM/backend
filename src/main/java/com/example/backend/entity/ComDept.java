package com.example.backend.entity;

import lombok.Data;
import java.util.List;

@Data
public class ComDept {
    private Integer deptno;
    private String deptnm;
    private Integer parentno;
    private String deleteflag;
    private List<ComDept> children;
}
