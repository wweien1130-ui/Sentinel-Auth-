package com.example.demo.DTO.OrganizeDTO;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.example.demo.Entity.Departments;
import com.example.demo.Entity.Organization;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;
@Data
public class DepartmentDTO {

    /**
     * 部门ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 部门名称
     */
    private String name;

    /**
     * 部门编码
     */
    private String code;

    /**
     * 父级部门ID
     */
    private Long parentId;

    /**
     * 部门层级
     */
    private Integer level;

    /**
     * 排序号
     */
    private Integer orderNum;

    /**
     * 部门描述
     */
    private String description;

    /**
     * 部门负责人ID
     */
    private Long leaderId;

    /**
     * 联系方式
     */
    private String contactInfo;

    /**
     * 状态（1-启用，0-禁用）
     */
    private Integer status;

    /**
     * 创建人ID
     */
    private Long createdBy;

    /**
     * 更新人ID
     */
    private Long updatedBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    // 从组织表继承的字段，便于前端直接访问
    /**
     * 所属组织名称
     */
    private String orgName;

    /**
     * 负责人
     */
    private String leader;

    /**
     * 联系电话
     */
    private String tel;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 组织状态
     */
    private Boolean organizationStatus;

    /**
     * 成立时间
     */
    private LocalDateTime createTime;

    /**
     * 组织信息
     */
    private Organization organization;

    private static DepartmentDTO fromEntity(Departments departments) {
        DepartmentDTO dto = new DepartmentDTO();
        BeanUtils.copyProperties(departments, dto);
        return dto;
    }

    public static DepartmentDTO fromEntity(Departments departments, Organization organization) {
        DepartmentDTO dto = new DepartmentDTO();
        BeanUtils.copyProperties(departments, dto);

        if(organization != null){
            dto.organization = organization;
            // 映射组织相关字段到部门DTO，方便前端直接访问
            dto.orgName = organization.getName();
            dto.leader = organization.getLeader();
            dto.tel = organization.getTel();
            dto.email = organization.getEmail();
            dto.organizationStatus = organization.getStatus();
            dto.createTime = organization.getCreateTime();
        }
        return dto;
    }
}
