package com.example.backend.entity;

import lombok.Data;

@Data
public class BoardFile {
    private Integer fileno;
    private Integer brdno;
    private String  filename;
    private String  realname;
    private Long    filesize;
}
