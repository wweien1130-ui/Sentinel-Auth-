package com.example.demo.DTO.SystemDTO.SystemBasicDTO;

import com.example.demo.Entity.SystemSettings;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SystemInfoDTO{
    /**
     * 系统名称
     */
    private String systemName;

    /**
     * 系统版本
     */
    private String systemVersion;

    /**
     * 系统描述
     */
    private String systemDescription;

    /**
     * 版权信息
     */
    private String copyright;


    public static SystemInfoDTO fromEntity(SystemSettings  s){
        SystemInfoDTO si = new SystemInfoDTO();
        si.setCopyright(s.getCopyright());
        si.setSystemName(s.getSystemName());
        si.setSystemDescription(s.getSystemDescription());
        si.setSystemVersion(s.getSystemVersion());
        return si;
    }
}
