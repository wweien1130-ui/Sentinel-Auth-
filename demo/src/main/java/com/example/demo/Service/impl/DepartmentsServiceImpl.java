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
    public PageInfo<DepartmentDTO> queryPageList
            (DepartmentDTO params, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);

        //查询部门表，关联组织信息
        List<DepartmentDTO> list = departmentsMapper.selectDepartmentWithOrganization(params);

        PageInfo<DepartmentDTO> pageInfo = new PageInfo<>(list);
        pageInfo.setTotal(pageInfo.getTotal());
        return pageInfo;
    }

    @Override
    public List<DepartmentDTO> getAllDepartments() {

        return departmentsMapper.selectAllDepartmentWithOrganization();
    }

    @Override
    public void add(DepartmentDTO params) {

        Departments departments = new Departments();
        BeanUtils.copyProperties(params, departments);
        departmentsMapper.insert(departments);

        // 2. 创建对应的组织信息
        Organization organization = new Organization();
        // 设置组织基本信息
        organization.setName(params.getOrgName() != null ? params.getOrgName() : params.getName());
        organization.setLeader(params.getLeader());
        organization.setTel(params.getTel());
        organization.setEmail(params.getEmail());
        organization.setStatus(params.getOrganizationStatus() != null ? params.getOrganizationStatus() : true);
        organization.setCreateTime(params.getCreateTime() != null ? params.getCreateTime() : java.time.LocalDateTime.now());

        // 设置组织编码和类型
        organization.setCode(params.getCode() != null ? "ORG_" + params.getCode() : "ORG_" + departments.getId());
        organization.setType("部门");

        // 设置父级组织ID（如果需要的话）
        if (params.getParentId() != null && params.getParentId() != 0) {
            organization.setParentId(params.getParentId());
        }

    }

    @Override
    public void Update(DepartmentDTO params) {

        Departments departments = new Departments();
        BeanUtils.copyProperties(params, departments);
        departmentsMapper.updateById(departments);

        // 2. 找到对应的组织记录并更新
        // 需要根据业务逻辑确定部门和组织之间的关联关系
        // 这里假设可以通过部门名称或编码找到对应的组织
        LambdaQueryWrapper<Organization> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Organization::getName, params.getName());
        Organization existingOrg = organizationMapper.selectOne(queryWrapper);

        if (existingOrg != null) {
            Organization organization = new Organization();
            organization.setId(existingOrg.getId()); // 使用正确的组织ID
            organization.setName(params.getOrgName());
            organization.setLeader(params.getLeader());
            organization.setTel(params.getTel());
            organization.setEmail(params.getEmail());
            organizationMapper.updateById(organization);
        }
    }
}
