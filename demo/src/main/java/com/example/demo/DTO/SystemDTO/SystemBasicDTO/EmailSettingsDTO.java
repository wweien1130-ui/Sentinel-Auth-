package com.example.demo.DTO.SystemDTO.SystemBasicDTO;

import com.example.demo.Entity.SystemSettings;
import lombok.Data;

@Data
public class EmailSettingsDTO {

    /**
     * SMTP服务器地址
     */
    private String smtpServer;

    /**
     * SMTP端口
     */
    private Integer smtpPort;

    /**
     * 发送邮箱
     */
    private String fromEmail;

    /**
     * 邮箱密码/授权码
     */
    private String emailPassword;

    /**
     * 启用SSL（1=启用，0=禁用）
     */
    private Boolean sslEnabled;


    public static EmailSettingsDTO  fromEntity(SystemSettings s ){
        EmailSettingsDTO esdto = new EmailSettingsDTO();
        esdto.setSmtpServer(s.getSmtpServer());
        esdto.setSmtpPort(s.getSmtpPort());
        esdto.setFromEmail(s.getFromEmail());
        esdto.setEmailPassword(s.getEmailPassword());
        esdto.setSslEnabled(s.getSslEnabled());
        return esdto;
    }
}
