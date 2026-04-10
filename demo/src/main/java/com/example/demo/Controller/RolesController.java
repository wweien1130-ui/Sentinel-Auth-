package com.example.demo.Controller;


import com.example.demo.Entity.RolePermissions;
import com.example.demo.Entity.Roles;
import com.example.demo.Service.IRolePermissionsService;
import com.example.demo.Service.IRolesService;
import com.example.demo.response.R;
import com.github.pagehelper.PageHelper;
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
import java.util.Map;

/**
 * <p>
 * 角色表 前端控制器
 * </p>
 *
 * @author author
 * @since 2026-03-11
 */
@Tag(name = "角色管理", description = "角色信息的增删改查及权限分配管理")
@RestController
@RequestMapping("/user/role")
public class RolesController {


    @Autowired
    private IRolesService rolesService;




    @Operation(
        summary = "分页查询角色列表",
        description = "分页查询角色信息列表，支持多条件筛选",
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
    public R<PageInfo<Roles>> queryPageList(
            @RequestBody Map<String,Object> params,
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize
    ){


        PageInfo<Roles> pageInfo = rolesService.queryPageList(params,pageNum,pageSize);
        return R.data(pageInfo);

    }


    @Operation(
        summary = "获取全部角色列表",
        description = "获取所有角色信息列表，不进行分页",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @GetMapping("/all")
    public  R<List<Roles>> queryAllList(){
        List<Roles> list = rolesService.list();
        return R.data(list);
    }


    @Operation(
        summary = "新增角色",
        description = "新增角色信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "新增成功"),
            @ApiResponse(responseCode = "500", description = "新增失败")
        }
    )
    @Parameters({
        @Parameter(name = "roles", description = "角色信息", required = true)
    })
    @PostMapping("/add")
    public R<Void> add(@RequestBody Roles roles){
        rolesService.add(roles);
        return R.success("添加成功");
    }

    @Operation(
        summary = "更新角色",
        description = "更新角色信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "更新成功"),
            @ApiResponse(responseCode = "500", description = "更新失败")
        }
    )
    @Parameters({
        @Parameter(name = "roles", description = "角色信息", required = true)
    })
    @PostMapping("/update")
    public R<Void> update(@RequestBody Roles roles){
        rolesService.updateById(roles);  // 传递整个对象进行更新
        return R.success("更新成功");
    }

    @Operation(
        summary = "删除角色",
        description = "根据ID删除指定的角色信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "500", description = "删除失败")
        }
    )
    @Parameters({
        @Parameter(name = "id", description = "角色ID", required = true)
    })
    @DeleteMapping("/delete/{id}")
    public R<Void> delete(@PathVariable Integer id){
        rolesService.removeById(id);
        return R.success("删除成功");
    }

    @Operation(
        summary = "批量删除角色",
        description = "根据ID列表批量删除角色信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "批量删除成功"),
            @ApiResponse(responseCode = "500", description = "批量删除失败")
        }
    )
    @Parameters({
        @Parameter(name = "ids", description = "角色ID列表", required = true)
    })
    @DeleteMapping("/batchDelete")
    public R<Void> batchDelete(@RequestBody List<Integer> ids){
        rolesService.removeByIds(ids);
        return R.success("批量删除成功");
    }


    @Operation(
        summary = "获取角色权限列表",
        description = "根据角色ID获取该角色拥有的权限ID列表",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @Parameters({
        @Parameter(name = "roleId", description = "角色ID", required = true)
    })
    @GetMapping("/permissions/{roleId}")
    public R<List<Long>> getRolePermissions(@PathVariable  Long roleId) {
        List<Long> list = rolesService.getPermissionIdsByRoleId(roleId);
        return R.data(list);
    }

    @Operation(
        summary = "分配角色权限",
        description = "为角色分配权限",
        responses = {
            @ApiResponse(responseCode = "200", description = "分配成功"),
            @ApiResponse(responseCode = "500", description = "分配失败")
        }
    )
    @Parameters({
        @Parameter(name = "params", description = "分配参数（包含roleId和permissionIds）", required = true)
    })
    @PostMapping("/assignPermissions")
    public R<Void>  assignPermissions(@RequestBody Map<String,Object> params) {

        Object roleobj = params.get("roleId");
        Long roleId = roleobj instanceof Integer ?
                Long.valueOf((Integer)roleobj) : Long.valueOf(roleobj.toString());

//        List<Long> permissionIds = List.of();
//        if (params.get("permissionIds") != null) {
//            permissionIds = (List<Long>) params.get("permissionIds");
//        }


        List<Long> permissionIds = null;
        Object permissionobj = params.get("permissionIds");
        if(permissionobj instanceof List){
            List<?> list = (List<?>)permissionobj;
             permissionIds = list.stream()
                    .map(id -> id instanceof Integer
                            ? Long.valueOf((Integer) id) : Long.valueOf(id.toString()))
                    .toList();

        }

        rolesService.deleteAllPermissionsByRoleId(roleId);

        if (permissionIds != null && !permissionIds.isEmpty()) {
            rolesService.assignPermissions(roleId, permissionIds);
        }
        return R.success("权限分配成功");
    }


}