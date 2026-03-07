package com.example.demo.DTO.SystemDTO.SystemBasicDTO;


import com.example.demo.Entity.SystemSettings;
import lombok.Data;

@Data
public class StorageSettingsDTO {
    /**
     * 文件存储路径
     */
    private String fileStoragePath;

    /**
     * 文件上传大小限制（MB）
     */
    private Integer maxFileSize;

    /**
     * 允许的文件类型，用逗号分隔
     */
    private String allowedFileTypes;


    public static StorageSettingsDTO fromEntity(SystemSettings ss) {
        StorageSettingsDTO ssdto = new StorageSettingsDTO();
        ssdto.setFileStoragePath(ss.getFileStoragePath());
        ssdto.setMaxFileSize(ss.getMaxFileSize());
        ssdto.setAllowedFileTypes(ss.getAllowedFileTypes());
        return ssdto;
    }

}


