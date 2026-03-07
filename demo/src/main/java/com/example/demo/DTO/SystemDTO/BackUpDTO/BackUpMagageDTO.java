package com.example.demo.DTO.SystemDTO.BackUpDTO;

import com.baomidou.mybatisplus.annotation.TableName;
import com.example.demo.Entity.BackupRecords;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;

@Data
@TableName("backup_records")
public class BackUpMagageDTO {

    /**
     * 备份文件名
     */
    private String fileName;

    /**
     * 备份时间
     */
    private LocalDateTime backupTime;

    /**
     * 文件大小
     */
    private String fileSize;

    /**
     * 备份类型（manual/automatic）
     */
    private String backupType;

    /**
     * 备份状态（SUCCESS/FAILED）
     */
    private String status;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 将BackupRecords实体转换为BackUpMagageDTO
     * **/
    public static BackUpMagageDTO fromEntity(BackupRecords entity) {
        BackUpMagageDTO dto = new BackUpMagageDTO();
        BeanUtils.copyProperties(entity,dto);
        return dto;
    }

    /**
     * 将BackUpMagageDTO实体转换为BackupRecords
     * **/
    public static BackupRecords toEntity(BackUpMagageDTO dto) {
        BackupRecords entity = new BackupRecords();
        BeanUtils.copyProperties(dto,entity);
        return entity;
    }
}