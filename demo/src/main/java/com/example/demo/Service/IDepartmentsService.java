package com.example.demo.Service;

import com.example.demo.DTO.OrganizeDTO.DepartmentDTO;
import com.example.demo.Entity.Departments;
import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * <p>
 * 部门表 服务类
 * </p>
 *
 * @author author
 * @since 2026-03-13
 */
public interface IDepartmentsService extends IService<Departments> {

    PageInfo<DepartmentDTO> queryPageList(DepartmentDTO params, Integer pageNum, Integer pageSize);

    List<DepartmentDTO> getAllDepartments();

    DepartmentDTO getById(Long id);

    void add(DepartmentDTO params);

    void Update(DepartmentDTO params);

    void deleteById(Long id);
}