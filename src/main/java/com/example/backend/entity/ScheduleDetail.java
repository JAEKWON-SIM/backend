package com.example.backend.entity;

import lombok.Data;

@Data
public class ScheduleDetail {
    private Integer ssno;
    private Integer sdseq;
    private String  sddate;
    private String  sdhour;
    private String  sdminute;
    private String  sstitle;
    private Integer userno;
    private String  fontcolor;
}
