package com.example.demo.Controller;


import com.example.demo.DTO.OrganizeDTO.DepartmentDTO;
import com.example.demo.Entity.Departments;
import com.example.demo.Entity.Users;
import com.example.demo.Service.IDepartmentsService;
import com.example.demo.Service.IUsersService;
import com.example.demo.response.R;
import com.github.pagehelper.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 部门表 前端控制器
 * </p>
 *
 * @author author
 * @since 2026-03-13
 */
@Tag(name = "部门管理", description = "部门信息的增删改查管理")
@RestController
@RequestMapping("/org/department")
public class DepartmentsController {

    @Autowired
    private IDepartmentsService iDepartmentsService;

    @Autowired
    private IUsersService iUsersService;

    @Operation(
        summary = "分页查询部门列表",
        description = "分页查询部门信息列表，支持多种条件筛选",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = PageInfo.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @Parameters({
        @Parameter(name = "params", description = "查询条件", required = true),
        @Parameter(name = "pageNum", description = "页码", required = true),
        @Parameter(name = "pageSize", description = "每页数量", required = true)
    })
    @PostMapping("/list")
    public R<PageInfo<DepartmentDTO>> queryPageList(
            @RequestBody DepartmentDTO params,
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize){
        PageInfo<DepartmentDTO> pageInfo = iDepartmentsService.queryPageList(params, pageNum, pageSize);
        return R.data(pageInfo);
    }

    @Operation(
        summary = "获取全部部门列表",
        description = "获取所有部门信息列表，不进行分页",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @GetMapping("/all")
    public R<List<DepartmentDTO>> getAllDepartments(){
        List<DepartmentDTO> list = iDepartmentsService.getAllDepartments();
        return R.data(list);
    }

    @Operation(
        summary = "新增部门",
        description = "新增部门信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "新增成功"),
            @ApiResponse(responseCode = "500", description = "新增失败")
        }
    )
    @Parameters({
        @Parameter(name = "params", description = "部门信息", required = true)
    })
    @PostMapping("/add")
    public R<Void> add(@RequestBody DepartmentDTO params){
        iDepartmentsService.add(params);
        return R.success("新增部门成功");
    }

    @Operation(
        summary = "更新部门",
        description = "更新部门信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "更新成功"),
            @ApiResponse(responseCode = "500", description = "更新失败")
        }
    )
    @Parameters({
        @Parameter(name = "params", description = "部门信息", required = true)
    })
    @PostMapping("/update")
    public R<Void> update(@RequestBody DepartmentDTO params){
        iDepartmentsService.Update(params);
        return R.success("更新部门成功");
    }

    @Operation(
        summary = "删除部门",
        description = "根据ID删除指定的部门信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "500", description = "删除失败")
        }
    )
    @Parameters({
        @Parameter(name = "id", description = "部门ID", required = true)
    })
    @DeleteMapping("/delete/{id}")
    public R<Void> delete(@PathVariable Long id){
        iDepartmentsService.deleteById(id);
        return R.success("删除部门成功");
    }

    @Operation(
        summary = "批量删除部门",
        description = "根据ID列表批量删除部门信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "批量删除成功"),
            @ApiResponse(responseCode = "500", description = "批量删除失败")
        }
    )
    @Parameters({
        @Parameter(name = "ids", description = "部门ID列表", required = true)
    })
    @DeleteMapping("/batchDelete")
    public R<Void> batchDelete(@RequestBody List<Long> ids){
        for (Long id : ids) {
            iDepartmentsService.deleteById(id);  // 使用自定义删除方法以处理关联信息
        }
        return R.success("批量删除部门成功");
    }

    @Operation(
        summary = "根据ID获取部门详情",
        description = "根据ID获取部门的详细信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = DepartmentDTO.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @Parameters({
        @Parameter(name = "id", description = "部门ID", required = true)
    })
    @GetMapping("/{id}")
    public R<DepartmentDTO> getById(@PathVariable Long id){
        DepartmentDTO department = iDepartmentsService.getById(id);
        return R.data(department);
    }

    @Operation(
        summary = "获取部门人员分布",
        description = "获取各部门的人员数量分布",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功",
                content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @GetMapping("/distribution")
    public R<List<Map<String, Object>>> getDepartmentDistribution(){
        List<DepartmentDTO> departments = iDepartmentsService.getAllDepartments();
        
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (DepartmentDTO dept : departments) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", dept.getName());
            item.put("value", 0);
            
            if (dept.getId() != null) {
                Long count = iUsersService.count(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Users>()
                        .eq(Users::getDepartmentId, dept.getId())
                );
                item.put("value", count);
            }
            result.add(item);
        }
        
        return R.data(result);
    }

}