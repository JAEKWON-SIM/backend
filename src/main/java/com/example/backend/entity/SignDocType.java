package com.example.backend.entity;

import lombok.Data;

@Data
public class SignDocType {
    private Integer dtno;
    private String  dttitle;
    private String  dtcontents;
    private String  deleteflag;
}
