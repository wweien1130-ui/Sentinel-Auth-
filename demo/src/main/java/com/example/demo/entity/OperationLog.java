package com.example.demo.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("operation_log")
@Schema(description = "操作日志实体")
public class OperationLog {
    /**
     * 主键ID // 主键ID，自增，唯一标识
     * **/
    @TableId(value = "id",type = IdType.AUTO)
    @Schema(description = "主键ID",example = "1")
    private Long id;

    /**
     * 操作的管理员ID// 操作的管理员ID，关联管理
     * **/
    @Schema(description = "操作的管理员ID",example = "1")
    @TableField(value = "admin_id")
    private Long adminId;

    /**
     * 操作人姓名// 操作人姓名，便于前端直接显示
     * **/
    @Schema(description = "操作人姓名",example = "张三")
    @TableField(value = "operator")
    private String operator;

    /**
     * 操作类型// 操作类型：create/update/delete/select/login/logout等
     * **/
    @Schema(description = "操作类型",example = "create")
    @TableField(value = "operation_type")
    private String operationType;

    /**
     * 操作模块// 操作模块：user/organization/system/permission等
     * **/
    @Schema(description = "操作模块",example = "user")
    @TableField(value = "module")
    private String module;


    /**
     * 操作内容 // 操作内容描述："新增用户张三"、"修改部门信息"等
     * **/
    @Schema(description = "操作内容",example = "创建用户")
    @TableField(value = "operation_content")
    private String operationContent;

    /**
     * IP地址
     * **/
    @Schema(description = "IP地址",example = "127.0.0.1")
    @TableField(value = "ip_address")
    private String ipAddress;


    /**
     * 用户代理// 用户代理（浏览器/设备信息）
     */
    @Schema(description = "用户代理")
    @TableField("user_agent")
    private String userAgent;

    /**
     * 操作时间// 操作发生的时间戳
     */
    @Schema(description = "操作时间")
    @TableField("operation_time")
    private LocalDateTime operationTime;

    /**
     * 操作结果// 操作状态：success/failure
     */
    @Schema(description = "操作结果", example = "success")
    private String status;

    /**
     * 错误信息// 错误信息（当status为failure时记录）
     */
    @Schema(description = "错误信息")
    @TableField("error_message")
    private String errorMessage;

    /**
     * 执行时间（毫秒）// 方法执行耗时（毫秒），用于性能监控
     */
    @Schema(description = "执行时间（毫秒）", example = "100")
    @TableField("execute_time")
    private Long executeTime;

    /**
     * 请求方法 // 请求方法：GET/POST/PUT/DELETE等
     */
    @Schema(description = "请求方法", example = "POST")
    @TableField("request_method")
    private String requestMethod;

    /**
     * 请求URL
     */
    @Schema(description = "请求URL")
    @TableField("request_url")
    private String requestUrl;


}
