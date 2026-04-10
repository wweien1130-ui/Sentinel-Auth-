package com.example.demo.Controller;


import com.example.demo.Entity.Organization;
import com.example.demo.Service.IOrganizationService;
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

import java.util.List;

/**
 * <p>
 * 组织表 前端控制器
 * </p>
 *
 * @author author
 * @since 2026-03-13
 */
@Tag(name = "组织管理", description = "组织信息的增删改查及树形结构管理")
@RestController
@RequestMapping("/org/organization")
public class OrganizationController {


    @Autowired
    private IOrganizationService organizationService;

    @Operation(
        summary = "获取组织树形结构",
        description = "获取组织的树形结构数据",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @GetMapping("/tree")
    public R<List<Organization>> getTree(){
        List<Organization> organization = organizationService.getOrgTree();
        return R.data(organization);
    }

    @Operation(
        summary = "分页查询组织列表",
        description = "分页查询组织信息列表",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = PageInfo.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @Parameters({
        @Parameter(name = "organization", description = "查询条件", required = true),
        @Parameter(name = "pageNum", description = "页码", required = true),
        @Parameter(name = "pageSize", description = "每页数量", required = true)
    })
    @PostMapping("/list")
    public R<PageInfo<Organization>> queryPageList(
            @RequestBody Organization organization,
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize){

        PageInfo<Organization> organizations =  organizationService.queryPageList(organization,pageNum,pageSize);
        return R.data(organizations);
    }


    @Operation(
        summary = "获取全部组织列表",
        description = "获取所有组织信息列表，不进行分页",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @GetMapping("/list")
    public R<List<Organization>> queryAllList(){
        List<Organization> organizations = organizationService.list();
        return R.data(organizations);
    }

    @Operation(
        summary = "新增组织",
        description = "新增组织信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "新增成功"),
            @ApiResponse(responseCode = "500", description = "新增失败")
        }
    )
    @Parameters({
        @Parameter(name = "organization", description = "组织信息", required = true)
    })
    @PostMapping("/add")
    public R<Void> add(@RequestBody Organization organization){
        organizationService.add(organization);
        return R.success("新增成功");
    }


    @Operation(
        summary = "更新组织",
        description = "更新组织信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "更新成功"),
            @ApiResponse(responseCode = "500", description = "更新失败")
        }
    )
    @Parameters({
        @Parameter(name = "organization", description = "组织信息", required = true)
    })
    @PostMapping("update")
    public R<Void> update(@RequestBody Organization organization){
        organizationService.updateById(organization);
        return R.success("修改成功");
    }

    @Operation(
        summary = "删除组织",
        description = "根据ID删除指定的组织信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "500", description = "删除失败")
        }
    )
    @Parameters({
        @Parameter(name = "id", description = "组织ID", required = true)
    })
    @DeleteMapping("delete/{id}")
    public R<Void> delete (@PathVariable Integer id){
        organizationService.removeById(id);
        return R.success("删除成功");
    }

    @Operation(
        summary = "根据ID获取组织详情",
        description = "根据ID获取组织的详细信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = Organization.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @Parameters({
        @Parameter(name = "id", description = "组织ID", required = true)
    })
    @GetMapping("/{id}")
    public R<Organization> getById(@PathVariable Integer id){
        return R.data(organizationService.getById(id));
    }





}