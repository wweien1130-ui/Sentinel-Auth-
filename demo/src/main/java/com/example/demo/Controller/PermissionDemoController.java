package com.example.demo.Controller;

import com.example.demo.annotation.RequiresPermissions;
import com.example.demo.response.R;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

/**
 * 示例权限控制控制器
 * 展示如何使用权限注解
 */
@Tag(name = "权限示例", description = "权限验证示例接口")
@RestController
@RequestMapping("/api/demo")
public class PermissionDemoController {

    /**
     * 需要用户列表权限才能访问
     */
    @RequiresPermissions("user:list")
    @GetMapping("/users")
    public R<String> getUsers() {
        return R.data("这是用户列表数据");
    }

    /**
     * 需要用户添加权限才能访问
     */
    @RequiresPermissions("user:add")
    @PostMapping("/users")
    public R<String> addUser() {
        return R.success("用户添加成功");
    }

    /**
     * 需要用户编辑权限才能访问
     */
    @RequiresPermissions("user:edit")
    @PutMapping("/users/{id}")
    public R<String> updateUser(@PathVariable Integer id) {
        return R.success("用户更新成功");
    }

    /**
     * 需要用户删除权限才能访问
     */
    @RequiresPermissions("user:delete")
    @DeleteMapping("/users/{id}")
    public R<String> deleteUser(@PathVariable Integer id) {
        return R.success("用户删除成功");
    }

    /**
     * 需要多个权限中的任意一个
     */
    @RequiresPermissions(value = {"admin:manage", "user:manage", "role:manage"}, logical = RequiresPermissions.Logical.OR)
    @GetMapping("/admin/dashboard")
    public R<String> adminDashboard() {
        return R.data("管理员仪表板数据");
    }

    /**
     * 需要同时拥有多个权限
     */
    @RequiresPermissions(value = {"user:list", "user:export"}, logical = RequiresPermissions.Logical.AND)
    @GetMapping("/users/export")
    public R<String> exportUsers() {
        return R.data("导出用户数据");
    }
}