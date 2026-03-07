package com.example.demo.Service;

import com.example.demo.DTO.LoginDTO;
import com.example.demo.response.R;

public interface LoginService {
    R<String> login(LoginDTO loginDTO);
}
