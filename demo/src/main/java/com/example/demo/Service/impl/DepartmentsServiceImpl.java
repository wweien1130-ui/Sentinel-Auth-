package com.example.demo.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.DTO.OrganizeDTO.DepartmentDTO;
import com.example.demo.Entity.Departments;
import com.example.demo.Entity.Organization;
import com.example.demo.Mapper.DepartmentsMapper;
import com.example.demo.Mapper.OrganizationMapper;
import com.example.demo.Service.IDepartmentsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 部门表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-03-13
 */
@Service
public class DepartmentsServiceImpl extends ServiceImpl<DepartmentsMapper, Departments> implements IDepartmentsService {

    @Autowired
    private DepartmentsMapper departmentsMapper;

    @Autowired
    private OrganizationMapper organizationMapper;

    @Override
    public PageInfo<DepartmentDTO> queryPageList(DepartmentDTO params, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);

        // 查询部门表，关联组织信息
        List<DepartmentDTO> list = departmentsMapper.selectDepartmentWithOrganization(params);

        return new PageInfo<>(list);
    }

    @Override
    public List<DepartmentDTO> getAllDepartments() {
        return departmentsMapper.selectAllDepartmentWithOrganization();
    }

    @Override
    public DepartmentDTO getById(Long id) {
        Departments department = departmentsMapper.selectById(id);
        if (department == null) {
            return null;
        }
        
        // 将部门实体转换为DTO
        DepartmentDTO dto = new DepartmentDTO();
        BeanUtils.copyProperties(department, dto);
        
        // 设置orgId为parentId的值
        dto.setOrgId(department.getOrgId());
        dto.setParentId(department.getParentId());
        
        // 设置remark字段（与description字段相同）
        dto.setRemark(department.getDescription());
        
        // 如果有组织信息，也关联过来
        if (department.getOrgId() != null && department.getOrgId() > 0) {
            Organization organization = organizationMapper.selectById(department.getOrgId());
            if (organization != null) {
                dto.setOrgName(organization.getName());
                dto.setLeader(organization.getLeader());
                dto.setTel(organization.getTel());
                dto.setEmail(organization.getEmail());
                dto.setOrganizationStatus(organization.getStatus());
                dto.setCreateTime(organization.getCreateTime());
            }
        }
        
        return dto;
    }

    @Override
    @Transactional
    public void add(DepartmentDTO params) {
        Departments department = new Departments();
        // 先复制所有属性
        BeanUtils.copyProperties(params, department);
        
        // 特殊处理orgId到parentId的映射
        if (params.getOrgId() != null) {
            department.setOrgId(params.getOrgId());
        }
        
        // 处理备注字段映射：如果提供了remark，则将其赋值给description
        if (params.getRemark() != null) {
            department.setDescription(params.getRemark());
        }
        
        // 设置创建时间
        department.setCreatedAt(LocalDateTime.now());
        department.setUpdatedAt(LocalDateTime.now());
        
        // 如果没有设置状态，默认为启用
        if (department.getStatus() == null) {
            department.setStatus(1);
        }
        
        departmentsMapper.insert(department);
        
        // 如果选择了组织，且需要同步更新组织信息
        if (department.getOrgId() != null && department.getOrgId() > 0) {
            // 获取对应的组织信息并更新相关字段
            Organization organization = organizationMapper.selectById(department.getOrgId());
            if (organization != null) {
                // 更新组织表中的相关信息
                if (params.getLeader() != null) {
                    organization.setLeader(params.getLeader());  // 部门负责人对应组织负责人
                }
                if (params.getTel() != null) {
                    organization.setTel(params.getTel());        // 部门电话对应组织电话
                }
                if (params.getEmail() != null) {
                    organization.setEmail(params.getEmail());    // 部门邮箱对应组织邮箱
                }
                
                // 更新组织信息
                organizationMapper.updateById(organization);
            }
        }
    }

    @Override
    @Transactional
    public void Update(DepartmentDTO params) {
        Departments department = new Departments();
        // 先复制所有属性
        BeanUtils.copyProperties(params, department);
        
        // 特殊处理orgId到parentId的映射
        if (params.getOrgId() != null) {
            department.setOrgId(params.getOrgId());
        }
        
        // 处理备注字段映射：如果提供了remark，则将其赋值给description
        if (params.getRemark() != null) {
            department.setDescription(params.getRemark());
        }
        
        // 设置更新时间
        department.setUpdatedAt(LocalDateTime.now());
        
        // 更新部门表
        departmentsMapper.updateById(department);
        
        // 如果部门信息变更影响到关联的组织信息，则同步更新组织表
        if (department.getOrgId() != null && department.getOrgId() > 0) {
            // 获取对应的组织信息
            Organization organization = organizationMapper.selectById(department.getOrgId());
            if (organization != null) {
                // 更新组织表中的相关信息
                organization.setLeader(params.getLeader());  // 部门负责人对应组织负责人
                organization.setTel(params.getTel());        // 部门电话对应组织电话
                organization.setEmail(params.getEmail());    // 部门邮箱对应组织邮箱
                
                // 更新组织信息
                organizationMapper.updateById(organization);
            }
        }
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        // 先获取要删除的部门信息
        Departments department = departmentsMapper.selectById(id);
        if (department == null) {
            return; // 部门不存在，直接返回
        }

        // 获取部门关联的组织ID
        Long orgId = department.getParentId();

        // 删除部门
        departmentsMapper.deleteById(id);

        // 如果该部门关联了组织，可以考虑是否需要更新组织信息
        // 这里可以根据业务需求决定是否要清理组织表中的关联信息
        if (orgId != null && orgId > 0) {
            // 可以选择重置组织的联系人信息，或者不做任何处理
            // 根据实际业务需求来决定删除部门后如何处理组织信息
        }
    }
}