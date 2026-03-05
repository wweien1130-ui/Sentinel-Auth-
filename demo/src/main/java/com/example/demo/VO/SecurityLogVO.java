package com.example.demo.VO;

import com.baomidou.mybatisplus.annotation.TableField;
import com.example.demo.entity.SecurityLog;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "安全日志VO")
public class SecurityLogVO {

//    @Autowired
//    private SecurityLog securityLog;

    @Schema(description = "时间")
    @TableField("actionTime")
    private LocalDateTime time;

    @Schema(description = "操作")
    @TableField("actionDesc")
    private String action;

    @Schema(description = "IP地址")
    @TableField("ipAddress")
    private String ip;

    @Schema(description = "结果")
    @TableField("result")
    private String result;


    //从SecurityLog转为SecurityLogVO
    public static SecurityLogVO fromEntity(SecurityLog securityLog) {
        SecurityLogVO vo = new SecurityLogVO();
        vo.setTime(securityLog.getActionTime());
        vo.setIp(securityLog.getIpAddress());
        vo.setResult(securityLog.getResult());
        vo.setAction(securityLog.getActionDesc());
        return vo;
    }
}
