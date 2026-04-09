package com.example.demo.DTO.UserDTO;

import com.baomidou.mybatisplus.annotation.TableField;
import com.example.demo.Entity.Users;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.time.LocalDate;
import java.util.List;

@Data
public class UserListDTO {

    /**
     * 用户ID
     * **/
    private Long id;

    /**
     * 用户名
     */
    @TableField("username")
    private String username;


    /**
     * 真实姓名
     */
    @TableField("name")
    private String name;

    /**
     * 性别
     */
    @TableField("sex")
    private String sex;

    /**
     * 手机号
     */
    @TableField("tel")
    private String tel;

    /**
     * 邮箱
     */
    @TableField("email")
    private String email;

    /**
     * 头像URL
     */
    @TableField("headurl")
    private String headurl;


    /**
     * 状态：0-禁用，1-启用
     */
    @TableField("status")
    private Integer status;

    @TableField("department_id")
    private Long departmentId;

    @TableField("position_id")
    private Long positionId;

    @TableField(exist = false)
    private String departmentName;

    @TableField(exist = false)
    private String positionName;

    @TableField(exist = false)
    private LocalDate startTime;

    @TableField(exist = false)
    private LocalDate endTime;

    /**
     * 角色列表
     */
    @TableField(exist = false)
    private List<String> roles;




public static UserListDTO fromEntity(Users entity) {
        UserListDTO dto = new UserListDTO();
        BeanUtils.copyProperties(entity,dto);
        return dto;
    }
}