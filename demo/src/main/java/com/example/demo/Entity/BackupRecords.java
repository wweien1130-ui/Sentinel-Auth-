package com.example.demo.Entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 备份记录表
 * </p>
 *
 * @author author
 * @since 2026-03-07
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("backup_records")
public class BackupRecords implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 备份文件名
     */
    private String fileName;

    /**
     * 文件大小
     */
    private String fileSize;

    /**
     * 备份类型（manual/automatic）
     */
    private String backupType;

    /**
     * 备份时间
     */
    private LocalDateTime backupTime;

    /**
     * 备份状态（SUCCESS/FAILED）
     */
    private String status;

    /**
     * 错误信息
     */
    private String errorMessage;


}
