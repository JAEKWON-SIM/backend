package com.example.backend.entity;

import lombok.Data;
import java.util.List;

@Data
public class Schedule {
    private Integer ssno;
    private String  sstitle;
    private String  sstype;
    private String  ssstartdate;
    private String  ssstarthour;
    private String  ssstartminute;
    private String  ssenddate;
    private String  ssendhour;
    private String  ssendminute;
    private String  ssrepeattype;
    private String  ssrepeatoption;
    private String  ssrepeatend;
    private String  sscontents;
    private String  ssisopen;
    private Integer userno;
    private String  usernm;
    private String  deleteflag;
    private List<ScheduleDetail> details;
}
