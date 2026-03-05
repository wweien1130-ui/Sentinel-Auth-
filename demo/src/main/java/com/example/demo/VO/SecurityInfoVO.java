package com.example.demo.VO;

import com.example.demo.DTO.SecuritySettingsDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Data
@Schema(description = "安全设置信息")
public class SecurityInfoVO {

    @Schema(description = "安全设置")
    @Autowired
    private SecuritySettingsDTO securitySettingsDTO;

    @Schema(description = "登录设备信息列表")
    @Autowired
    private List<LoginDeviceVO>  loginDeviceVOList;

}
