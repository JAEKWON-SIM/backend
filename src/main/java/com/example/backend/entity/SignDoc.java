package com.example.backend.entity;

import lombok.Data;

@Data
public class SignDoc {
    private Long    docno;
    private String  doctitle;
    private String  doccontents;
    private String  deleteflag;
    private String  docstatus;
    private String  docstatusNm;
    private Integer docstep;
    private Integer dtno;
    private String  dttitle;
    private String  updatedate;
    private Integer userno;
    private String  usernm;
    private String  deptnm;
    private String  docsignpath;
}
