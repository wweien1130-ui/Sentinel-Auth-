package com.example.demo.DTO.UserDTO;

import lombok.Data;

/**
 * 用户数据统计DTO
 */
@Data
public class UserStatisticsDTO {
    
    /**
     * 总用户数
     */
    private long totalUsers;
    
    /**
     * 活跃用户数
     */
    private long activeUsers;
    
    /**
     * 角色数量
     */
    private long roleCount;
    
    /**
     * 部门数量
     */
    private long departmentCount;
    
    /**
     * 职位数量
     */
    private long positionCount;
    
    /**
     * 今日新增用户数
     */
    private long todayNewUsers;
    
    /**
     * 最近7天新增用户数
     */
    private long sevenDaysNewUsers;
    
    /**
     * 最近30天新增用户数
     */
    private long thirtyDaysNewUsers;
}
