package com.example.demo.Controller;


import com.example.demo.Entity.RolePermissions;
import com.example.demo.Entity.Roles;
import com.example.demo.Service.IRolePermissionsService;
import com.example.demo.Service.IRolesService;
import com.example.demo.response.R;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import io.swagger.models.auth.In;
import org.apache.ibatis.annotations.Delete;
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
@RestController
@RequestMapping("/roles")
public class RolesController {


    @Autowired
    private IRolesService rolesService;

    @Autowired
    private IRolePermissionsService rolePermissionsService;


    @PostMapping("/list")
    public R<PageInfo<Roles>> queryPageList(
            @RequestBody Map<String,Object> params,
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize
    ){


        PageInfo<Roles> pageInfo = rolesService.queryPageList(params,pageNum,pageSize);
        return R.data(pageInfo);

    }


    @GetMapping("/all")
    public  R<List<Roles>> queryAllList(){
        List<Roles> list = rolesService.list();
        return R.data(list);
    }


    @PostMapping("/add")
    public R<Void> add(@RequestBody Roles roles){
        rolesService.add(roles);
        return R.success("添加成功");
    }

    @PostMapping("/update")
    public R<Void> update(@RequestBody Roles roles){
        rolesService.updateById(roles);  // 传递整个对象进行更新
        return R.success("更新成功");
    }

    @DeleteMapping("/delete/{id}")
    public R<Void> delete(@PathVariable Integer id){
        rolesService.removeById(id);
        return R.success("删除成功");
    }

    @DeleteMapping("/batchDelete")
    public R<Void> batchDelete(@RequestBody List<Integer> ids){
        rolesService.removeByIds(ids);
        return R.success("批量删除成功");
    }


    @GetMapping("/permissions/{roleId}")
    public R<List<Long>> getRolePermissions(@PathVariable  Long roleId) {
        List<Long> list = rolesService.getPermissionIdsByRoleId(roleId);
        return R.data(list);
    }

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
