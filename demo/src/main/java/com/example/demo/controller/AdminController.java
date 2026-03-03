package com.example.demo.controller;

import com.example.demo.annotation.OperationLog;
import lombok.extern.slf4j.Slf4j;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.entity.Admin;
import com.example.demo.exception.BussinessException;
import com.example.demo.response.R;
import com.example.demo.response.ResponseCode;
import com.example.demo.service.AdminService;
import com.example.demo.util.FileUploadUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;
@Tag(name = "管理员信息管理")
@RestController
@RequestMapping("/admin")
@Slf4j
public class AdminController {
    @Resource
    private AdminService adminService;


    /**
     * 是否成功
     * 如果失败，需要直到错误信息
     * 如果成功，返回数据
     * **/


    //@Operation(summary = "新增管理员信息")
    //@PostMapping("/add")
//    @CrossOrigin
    /*public R<Long> add (@RequestBody Admin admin){

        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Admin::getUsername,admin.getUsername());
        long count = adminService.count(queryWrapper);
        if(count > 0){
            throw new BussinessException(ResponseCode.USERNAME_EXIST);
        }


        adminService.save(admin);
        return R.success(admin.getId().toString());
    }
    */


//    @OperationLog(module = "管理员管理",operationType = "SELECT",value = "查询管理员信息")
    @Operation(summary = "查询管理员信息")
    @GetMapping("/list")
//    @CrossOrigin
    public R<List<Admin>> list (){


        List<Admin> list = adminService.list();
        return R.data(list);
    }


//    @OperationLog(module = "管理员管理",operationType = "SELECT",value = "查询管理员信息(分页查询)")
    @Operation(summary = "查询管理员信息(分页查询)")
    @PostMapping ("/list")
//    @CrossOrigin
    public R<PageInfo<Admin>> listByPage (@RequestBody Admin admin,@RequestParam Integer pageNum,@RequestParam Integer pageSize){

        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();

        queryWrapper.like(admin.getName()!=null,Admin::getName,admin.getName());
        queryWrapper.like(admin.getTel()!=null, Admin::getTel,admin.getTel());
        PageHelper.startPage(pageNum,pageSize);
        List<Admin> list = adminService.list(queryWrapper);
        PageInfo<Admin> pageInfo = new PageInfo<>(list);
        return R.data(pageInfo);
    }

    @OperationLog(module = "管理员管理",operationType = "UPDATE",value = "修改管理员信息")
    @Operation(summary = "修改管理员信息")
    @PostMapping("/update")
//    @CrossOrigin
    public R<Long> update (@RequestBody Admin admin){
        adminService.updateById(admin);
        return R.success();
    }

    @OperationLog(module = "管理员管理",operationType = "UPDATE",value = "修改管理员信息并上传头像")
    @Operation(summary = "修改管理员信息并上传头像")
    @PostMapping(value = "/updateWithAvatar")
    public R<Long> updateWithAvatar(@RequestPart("admin") String adminJson, @RequestPart(value = "file", required = false) MultipartFile file) {
        log.info("接收到修改管理员并上传头像请求，adminJson长度: {}，文件名: {}",
                adminJson != null ? adminJson.length() : 0,
                file != null ? file.getOriginalFilename() : "null");

        try {
            // 将JSON字符串转换为Admin对象
            ObjectMapper objectMapper = new ObjectMapper();
            Admin admin = objectMapper.readValue(adminJson, Admin.class);
            log.info("成功解析管理员信息，用户名: {}", admin.getUsername());

            R<Long> result = adminService.updateWithAvatar(admin, file);
            if (result != null && result.getCode() != null && result.getCode().equals(ResponseCode.SUCCESS.getCode())) {
                log.info("管理员更新结果: 成功");
            } else {
                log.warn("管理员更新结果: 失败，原因: {}", result != null ? result.getMessage() : "返回结果为 null");
            }
            return result;
        } catch (Exception e) {
            log.error("修改管理员并上传头像时发生异常", e);
            return R.fail(ResponseCode.ERROR.getCode(), "解析管理员信息失败: " + e.getMessage());
        }
    }

    @OperationLog(module = "管理员管理",operationType = "DELETE",value = "删除管理员")
    @Operation(summary = "删除管理员信息")
    @DeleteMapping("/delete/{id}")
//    @CrossOrigin(origins = "*", allowedHeaders = "*")
    public R<Void> delete(@PathVariable Long id){
        adminService.removeById(id);
        return R.success();
    }

    @OperationLog(module = "管理员管理",operationType = "BATCH_DELETE",value = "批量删除管理员")
    @Operation(summary = "批量删除管理员信息")
    @DeleteMapping("/batchDelete")
    public R<Void> batchDelete(@RequestBody List<Long> ids){
        log.info("接收到批量删除请求以,ID列表：{}",ids);
        if(ids == null || ids.isEmpty()){
            return R.fail(ResponseCode.ERROR.getCode(),"ID列表不能为空");
        }

        R<Void> result = adminService.batchDelete(ids);
        log.info("批量删除结果:{}",result.getMessage());
        return result;
    }


    /**
     * 将上传的头像先暂时存到本地，返回头像的访问路径
     * **/
    @OperationLog(module = "管理员管理",operationType = "UPLOAD",value = "上传头像")
    @Operation(summary = "上传头像")
    @PostMapping("/uploadAvatar")
//    @CrossOrigin(origins = "*", allowedHeaders = "*")
    public R<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        log.info("接收到头像上传请求，文件名: {}", file.getOriginalFilename());
        R<String> result = adminService.uploadAvatar(file);
        log.info("头像上传结果: {}", result.getMessage());
        return result;
    }

    /**
     * 如果本地有头像，直接用，没有也可无头像添加用户
     * **/

    @OperationLog(module = "管理员管理",operationType = "create",value = "新增管理员")

    @Operation(summary = "新增管理员信息并上传头像")
    @PostMapping(value = "/addWithAvatar")
    public R<Long> addWithAvatar(@RequestPart("admin") String adminJson, @RequestPart(value = "file", required = false) MultipartFile file) {
        log.info("接收到新增管理员并上传头像请求，adminJson长度: {}，文件名: {}",
                adminJson != null ? adminJson.length() : 0,
                file != null ? file.getOriginalFilename() : "null");

        try {
            // 将JSON字符串转换为Admin对象
            ObjectMapper objectMapper = new ObjectMapper();
            Admin admin = objectMapper.readValue(adminJson, Admin.class);
            log.info("成功解析管理员信息，用户名: {}", admin.getUsername());

            R<Long> result = adminService.addWithAvatar(admin, file);
            // 根据返回 code 判断是否成功，避免日志和真实结果不一致
            if (result != null && result.getCode() != null && result.getCode().equals(ResponseCode.SUCCESS.getCode())) {
                log.info("管理员创建结果: 成功，ID: {}", result.getData());
            } else {
                log.warn("管理员创建结果: 失败，原因: {}", result != null ? result.getMessage() : "返回结果为 null");
            }
            return result;
        } catch (Exception e) {
            log.error("新增管理员并上传头像时发生异常", e);
            return R.fail(ResponseCode.ERROR.getCode(), "解析管理员信息失败: " + e.getMessage());
        }
    }
}