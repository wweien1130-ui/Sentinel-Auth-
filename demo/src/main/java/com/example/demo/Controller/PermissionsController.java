package com.example.demo.Controller;


import com.example.demo.DTO.PermissionDTO.PermissionDTO;
import com.example.demo.Entity.Permissions;
import com.example.demo.Service.IPermissionsService;
import com.example.demo.VO.PermissionTreeVO;
import com.example.demo.response.R;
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
@RestController
@RequestMapping("/permissions")
public class PermissionsController {

    @Autowired
    private IPermissionsService permissionsService;

    /**
     * 获取权限列表（VO树形结构）
     * @returns R<List<PermissionTreeVO>>
     */
    @GetMapping("/tree")
    public R<List<PermissionTreeVO>> queryTreeList(){
        List<PermissionTreeVO> permissionsList = permissionsService.queryTreeList();
        return R.data(permissionsList);
    }

    @GetMapping("/all")
    public R<List<Permissions>> queryAllList(){
        List<Permissions> list = permissionsService.list();
        return R.data(list);
    }

    @PostMapping("/add")
    public R<Void> add(@RequestBody PermissionDTO pd){
        permissionsService.add(pd);
        return R.success("添加成功");
    }

    @PostMapping("/update")
    public R<Void> update(@RequestBody PermissionDTO pd){
        Permissions ps = new Permissions();
        BeanUtils.copyProperties(ps,pd);
        permissionsService.updateById(ps);
        return R.success("修改成功");
    }

    @DeleteMapping("/delete/{id}")
    public R<Void> delete(@PathVariable Integer id){
        permissionsService.removeById(id);
        return R.success("删除成功");
    }

    @DeleteMapping("batchDelete")
    public R<Void> deleteBatch(@RequestBody List<Integer> ids){
        permissionsService.removeByIds(ids);
        return R.success("批量删除成功");
    }


}
