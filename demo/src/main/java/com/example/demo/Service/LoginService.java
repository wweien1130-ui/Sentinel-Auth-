package com.example.demo.Service;

import com.example.demo.DTO.LoginDTO;
import com.example.demo.VO.LoginResultVO;

public interface LoginService {
    LoginResultVO login(LoginDTO loginDTO);
}