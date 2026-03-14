package com.example.demo.Controller;


import com.example.demo.DTO.OrganizeDTO.DepartmentDTO;
import com.example.demo.Entity.Departments;
import com.example.demo.Service.IDepartmentsService;
import com.example.demo.response.R;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 部门表 前端控制器
 * </p>
 *
 * @author author
 * @since 2026-03-13
 */
@RestController
@RequestMapping("/department")
public class DepartmentsController {

    @Autowired
    private IDepartmentsService iDepartmentsService;

    @PostMapping("/list")
    public R<PageInfo<DepartmentDTO>> queryPageList(
            @RequestBody DepartmentDTO params,
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize){
        PageInfo<DepartmentDTO> pageInfo = iDepartmentsService.queryPageList(params, pageNum, pageSize);
        return R.data(pageInfo);
    }


    @GetMapping("/all")
    public R<List<DepartmentDTO>> getAllDepartments(){
        List<DepartmentDTO> list = iDepartmentsService.getAllDepartments();
        return R.data(list);
    }

    @PostMapping("/add")
    public R<Void> add(@RequestBody DepartmentDTO params){
        iDepartmentsService.add(params);
        return R.success();
    }

    @PostMapping("/update")
    public R<Void> update(@RequestBody DepartmentDTO params){
        iDepartmentsService.Update(params);
        return R.success();
    }


}
