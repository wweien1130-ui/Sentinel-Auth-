package com.example.demo.Entity;

import com.baomidou.mybatisplus.annotation.TableField;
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
 * 系统设置表
 * </p>
 *
 * @author author
 * @since 2026-03-08
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("system_settings")
public class SystemSettings implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 系统名称
     */
    @TableField("system_name")
    private String systemName;

    /**
     * 系统版本
     */
    @TableField("system_version")
    private String systemVersion;

    /**
     * 系统描述
     */
    @TableField("system_description")
    private String systemDescription;

    /**
     * 版权信息
     */
    @TableField("copyright")
    private String copyright;

    /**
     * SMTP服务器地址
     */
    @TableField("smtp_server")
    private String smtpServer;

    /**
     * SMTP端口
     */
    @TableField("smtp_port")
    private Integer smtpPort;

    /**
     * 发送邮箱
     */
    @TableField("from_email")
    private String fromEmail;

    /**
     * 邮箱密码/授权码
     */
    @TableField("email_password")
    private String emailPassword;

    /**
     * 启用SSL（1=启用，0=禁用）
     */
    @TableField("ssl_enabled")
    private Boolean sslEnabled;

    /**
     * 文件存储路径
     */
    @TableField("file_storage_path")
    private String fileStoragePath;

    /**
     * 文件上传大小限制（MB）
     */
    @TableField("max_file_size")
    private Integer maxFileSize;

    /**
     * 允许的文件类型，用逗号分隔
     */
    @TableField("allowed_file_types")
    private String allowedFileTypes;

    /**
     * 自动备份（1=启用，0=禁用）
     */
    @TableField("auto_backup")
    private Boolean autoBackup;

    /**
     * 备份周期（daily/weekly/monthly）
     */
    @TableField("backup_cycle")
    private String backupCycle;

    /**
     * 保留备份数
     */
    @TableField("keep_backups")
    private Integer keepBackups;

    /**
     * 备份路径
     */
    @TableField("backup_path")
    private String backupPath;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;


}
