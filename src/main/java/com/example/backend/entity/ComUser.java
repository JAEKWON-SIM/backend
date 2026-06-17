package com.example.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
public class ComUser {
    private Integer userno;
    private String userid;
    private String usernm;
    @JsonIgnore
    private String userpw;
    private String email;
    private String userrole;
    private String userpos;
    private String photo;
    private Integer deptno;
    private String deptnm;
    private String deleteflag;
}
