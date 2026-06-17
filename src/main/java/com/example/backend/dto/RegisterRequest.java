package com.example.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 회원가입 요청 데이터를 담는 DTO.
 * Jakarta Bean Validation 어노테이션으로 입력값을 선언적으로 검증한다.
 */
public class RegisterRequest {

    /** 사용자 아이디 (공백 불가) */
    @NotBlank(message = "아이디를 입력해주세요.")
    private String userid;

    /** 이메일 (공백 불가, 이메일 형식 필수) */
    @NotBlank(message = "이메일을 입력해주세요.")
    @Email(message = "이메일 형식이 올바르지 않습니다.")
    private String email;

    /** 비밀번호 (최소 4자 이상) */
    @NotBlank(message = "비밀번호를 입력해주세요.")
    @Size(min = 4, message = "비밀번호는 4자 이상이어야 합니다.")
    private String userpw;

    public String getUserid() { return userid; }
    public void setUserid(String userid) { this.userid = userid; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getUserpw() { return userpw; }
    public void setUserpw(String userpw) { this.userpw = userpw; }
}
