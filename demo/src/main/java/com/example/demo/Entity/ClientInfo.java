package com.example.demo.Entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "客户端信息")
/**
 * 客户端信息内部类
 */
public class ClientInfo {

    private String ipAddress;
    private String userAgent;
    private String location;
}
