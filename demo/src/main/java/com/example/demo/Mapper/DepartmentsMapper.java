package com.example.demo.Mapper;

import com.example.demo.DTO.OrganizeDTO.DepartmentDTO;
import com.example.demo.Entity.Departments;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 * 部门表 Mapper 接口
 * </p>
 *
 * @author author
 * @since 2026-03-13
 */
public interface DepartmentsMapper extends BaseMapper<Departments> {

    List<DepartmentDTO> selectDepartmentWithOrganization(DepartmentDTO params);

    List<DepartmentDTO> selectAllDepartmentWithOrganization();
}
