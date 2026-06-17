package com.example.backend.entity;

import lombok.Data;

@Data
public class BoardReply {
    private Integer reno;
    private Integer brdno;
    private String  brdtitle;
    private String  bgname; // 게시판 그룹명 (타임라인 표시용)
    private Integer userno;
    private String  rewriter;
    private String  rememo;
    private Integer reparent;
    private Integer redepth;
    private Integer reorder;
    private String  redate;
    private String  redeleteflag;
    private String  photo;
}
