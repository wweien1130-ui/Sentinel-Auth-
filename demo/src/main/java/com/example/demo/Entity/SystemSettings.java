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
 * 系统设置表
 * </p>
 *
 * @author author
 * @since 2026-03-07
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

    /**
     * 自动备份（1=启用，0=禁用）
     */
    private Boolean autoBackup;

    /**
     * 备份周期（daily/weekly/monthly）
     */
    private String backupCycle;

    /**
     * 保留备份数
     */
    private Integer keepBackups;

    /**
     * 备份路径
     */
    private String backupPath;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;


    public void vart() {

    }
}
