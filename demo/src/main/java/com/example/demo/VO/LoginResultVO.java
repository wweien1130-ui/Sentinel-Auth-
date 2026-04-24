package com.example.demo.VO;

import lombok.Data;

import java.util.List;

@Data
public class LoginResultVO {
    private String token;
    private String username;
    private Long userId;
    private List<String> permissions;
    private List<String> roles;
}