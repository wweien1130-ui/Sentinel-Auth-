package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.entity.Admin;
import com.example.demo.exception.BussinessException;
import com.example.demo.response.R;
import com.example.demo.response.ResponseCode;
import com.example.demo.service.AdminService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@Tag(name = "管理员信息管理")
@RestController
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private AdminService adminService;

     /**
     * 是否成功
     * 如果失败，需要直到错误信息
     * 如果成功，返回数据
     * **/

    @Operation(summary = "新增管理员信息")
    @PostMapping("/add")
    @CrossOrigin
    public R<Long> add (@RequestBody Admin admin){

        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Admin::getName,admin.getName());
        long count = adminService.count(queryWrapper);
        if(count > 0){
            throw new BussinessException(ResponseCode.USERNAME_EXIST);
        }


        adminService.save(admin);
        return R.success();
    }

    @Operation(summary = "查询管理员信息")
    @GetMapping("/list")
    @CrossOrigin
    public R<List<Admin>> list (){


        List<Admin> list = adminService.list();
        return R.data(list);
    }


    @Operation(summary = "查询管理员信息(分页查询)")
    @PostMapping ("/list")
    @CrossOrigin
    public R<PageInfo<Admin>> listByPage (@RequestBody Admin admin,@RequestParam Integer pageNum,@RequestParam Integer pageSize){

        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();

        queryWrapper.like(admin.getName()!=null,Admin::getName,admin.getName());
        queryWrapper.like(admin.getTel()!=null, Admin::getTel,admin.getTel());
        PageHelper.startPage(pageNum,pageSize);
        List<Admin> list = adminService.list(queryWrapper);
        PageInfo<Admin> pageInfo = new PageInfo<>(list);
        return R.data(pageInfo);
    }

    @Operation(summary = "修改管理员信息")
    @PostMapping("/update")
    @CrossOrigin
    public R<Long> update (@RequestBody Admin admin){
        adminService.updateById(admin);
        return R.success();
    }

    @Operation(summary = "删除管理员信息")
    @DeleteMapping("/delete/{id}")
    @CrossOrigin(origins = "*", allowedHeaders = "*")
    public R<Void> delete(@PathVariable Long id){
        adminService.removeById(id);
        return R.success();
    }
}
