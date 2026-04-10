package com.example.demo.Controller;


import com.example.demo.DTO.PermissionDTO.PermissionDTO;
import com.example.demo.Entity.Permissions;
import com.example.demo.Service.IPermissionsService;
import com.example.demo.VO.PermissionTreeVO;
import com.example.demo.response.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 权限表 前端控制器
 * </p>
 *
 * @author author
 * @since 2026-03-11
 */
@Tag(name = "权限管理", description = "权限信息的增删改查及树形结构管理")
@RestController
@RequestMapping("/user/permission-manage")
public class PermissionsController {

    @Autowired
    private IPermissionsService permissionsService;

    /**
     * 获取权限列表（VO树形结构）
     * @returns R<List<PermissionTreeVO>>
     */
    @Operation(
        summary = "获取权限树形结构",
        description = "获取权限的树形结构数据",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @GetMapping("/tree")
    public R<List<PermissionTreeVO>> queryTreeList(){
        List<PermissionTreeVO> permissionsList = permissionsService.queryTreeList();
        return R.data(permissionsList);
    }

    @Operation(
        summary = "获取全部权限列表",
        description = "获取所有权限信息列表，不进行分页",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @GetMapping("/all")
    public R<List<Permissions>> queryAllList(){
        List<Permissions> list = permissionsService.list();
        return R.data(list);
    }

    @Operation(
        summary = "新增权限",
        description = "新增权限信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "新增成功"),
            @ApiResponse(responseCode = "500", description = "新增失败")
        }
    )
    @Parameters({
        @Parameter(name = "pd", description = "权限信息", required = true)
    })
    @PostMapping("/add")
    public R<Void> add(@RequestBody PermissionDTO pd){
        permissionsService.add(pd);
        return R.success("添加成功");
    }

    @Operation(
        summary = "更新权限",
        description = "更新权限信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "更新成功"),
            @ApiResponse(responseCode = "500", description = "更新失败")
        }
    )
    @Parameters({
        @Parameter(name = "pd", description = "权限信息", required = true)
    })
    @PostMapping("/update")
    public R<Void> update(@RequestBody PermissionDTO pd){
        Permissions ps = new Permissions();
        BeanUtils.copyProperties(pd,ps); // 修正了BeanUtils.copyProperties的参数顺序
        permissionsService.updateById(ps);
        return R.success("修改成功");
    }

    @Operation(
        summary = "删除权限",
        description = "根据ID删除指定的权限信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "删除成功"),
            @ApiResponse(responseCode = "500", description = "删除失败")
        }
    )
    @Parameters({
        @Parameter(name = "id", description = "权限ID", required = true)
    })
    @DeleteMapping("/delete/{id}")
    public R<Void> delete(@PathVariable Integer id){
        permissionsService.removeById(id);
        return R.success("删除成功");
    }

    @Operation(
        summary = "批量删除权限",
        description = "根据ID列表批量删除权限信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "批量删除成功"),
            @ApiResponse(responseCode = "500", description = "批量删除失败")
        }
    )
    @Parameters({
        @Parameter(name = "ids", description = "权限ID列表", required = true)
    })
    @DeleteMapping("batchDelete")
    public R<Void> deleteBatch(@RequestBody List<Integer> ids){
        permissionsService.removeByIds(ids);
        return R.success("批量删除成功");
    }


}