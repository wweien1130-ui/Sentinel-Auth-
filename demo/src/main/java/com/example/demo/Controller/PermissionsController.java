package com.example.demo.Controller;


import com.example.demo.Entity.Permissions;
import com.example.demo.Service.IPermissionsService;
import com.example.demo.response.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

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

    @GetMapping("/tree")
    public R<List<Permissions>> queryTreeList(){
        List<Permissions> permissionsList = permissionsService.queryTreeList();
        return R.data(permissionsList);
    }


}
