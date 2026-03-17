package com.example.demo.DTO.OrganizeDTO;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.example.demo.Entity.Departments;
import com.example.demo.Entity.Organization;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;
import java.util.List;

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
     * 所属组织ID（对应parent_id）
     */
    private Long orgId;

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
     * 备注（与description字段对应，用于前端显示）
     */
    private String remark;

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



    /**
     * 日期范围查询（格式：["开始日期", "结束日期"]）
     * 用于前端的时间范围查询
     */
    private List<String> dateRange;


    private static DepartmentDTO fromEntity(Departments departments) {
        DepartmentDTO dto = new DepartmentDTO();
        BeanUtils.copyProperties(departments, dto);
        
        // 设置orgId为parentId的值
        dto.setOrgId(departments.getParentId());
        
        // 设置remark字段（与description字段相同）
        dto.setRemark(departments.getDescription());
        return dto;
    }

    public static DepartmentDTO fromEntity(Departments departments, Organization organization) {
        DepartmentDTO dto = new DepartmentDTO();
        BeanUtils.copyProperties(departments, dto);
        
        // 设置orgId为parentId的值
        dto.setOrgId(departments.getParentId());
        
        // 设置remark字段（与description字段相同）
        dto.setRemark(departments.getDescription());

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