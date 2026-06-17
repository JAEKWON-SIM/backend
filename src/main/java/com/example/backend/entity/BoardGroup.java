package com.example.backend.entity;

import lombok.Data;
import java.util.List;

@Data
public class BoardGroup {
    private Integer bgno;
    private String  bgname;
    private Integer bgparent;
    private String  bgdeleteflag;
    private String  bgused;
    private String  bgreply;
    private String  bgreadonly;
    private String  bgnotice;
    private List<BoardGroup> children;
}
