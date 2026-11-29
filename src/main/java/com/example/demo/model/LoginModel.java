package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginModel {
    private String user_id;
    private String mail_address;

    @JsonIgnore
    private String password;
    @JsonIgnore
    private String solt;
//    private String token;
    private String user_name;
}
