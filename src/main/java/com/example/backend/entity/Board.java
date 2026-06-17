package com.example.backend.entity;

import lombok.Data;
import java.util.List;

@Data
public class Board {
    private Integer brdno;
    private Integer bgno;
    private String  brdtitle;
    private Integer userno;
    private String  brdwriter;
    private String  brdmemo;
    private String  brddate;
    private String  brdnotice;
    private Integer brdlike;
    private String  brddeleteflag;
    private String  bgname;
    private Integer brdhit;
    private Integer filecnt;
    private Integer replycnt;
    private Integer brdlikechk;
    private List<BoardFile>  files;
    private List<BoardReply> replies;
}
