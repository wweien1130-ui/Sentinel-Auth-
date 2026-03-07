package com.example.demo.DTO.SystemDTO.SystemBasicDTO;

import com.example.demo.Entity.SystemSettings;
import lombok.Data;

@Data
public class SystemBasicDTO {
    private SystemInfoDTO system;
    private EmailSettingsDTO email;
    private StorageSettingsDTO storage;

    public static SystemBasicDTO fromDTO(
      SystemInfoDTO systemInfoDTO
    , EmailSettingsDTO emailSettingsDTO
     , StorageSettingsDTO storageSettingsDTO){
        SystemBasicDTO dto = new SystemBasicDTO();
        dto.system = systemInfoDTO;
        dto.email = emailSettingsDTO;
        dto.storage = storageSettingsDTO;
        return dto;
    }


    /**
     * 将获取的SystemInfoDTO转换为SystemSettings实体
     * **/
    public static SystemSettings toEntity(SystemSettings s,SystemBasicDTO systemBasicDTO){
        /*
          将SystemInfoDTO的属性赋值给SystemSettings实体
          */
        s.setSystemName(systemBasicDTO.getSystem().getSystemName());
        s.setSystemVersion(systemBasicDTO.getSystem().getSystemVersion());
        s.setSystemDescription(systemBasicDTO.getSystem().getSystemDescription());
        s.setCopyright(systemBasicDTO.getSystem().getCopyright());


        /*
          将EmailSettingsDTO的属性赋值给SystemSettings实体
          **/
        s.setSmtpServer(systemBasicDTO.getEmail().getSmtpServer());
        s.setSmtpPort(systemBasicDTO.getEmail().getSmtpPort());
        s.setFromEmail(systemBasicDTO.getEmail().getFromEmail());
        s.setEmailPassword(systemBasicDTO.getEmail().getEmailPassword());
        s.setSslEnabled(systemBasicDTO.getEmail().getSslEnabled());



        /*
          将StorageSettingsDTO的属性赋值给SystemSettings实体
          **/
        s.setFileStoragePath(systemBasicDTO.getStorage().getFileStoragePath());
        s.setMaxFileSize(systemBasicDTO.getStorage().getMaxFileSize());
        s.setAllowedFileTypes(systemBasicDTO.getStorage().getAllowedFileTypes());

        return s;
    }




    }

