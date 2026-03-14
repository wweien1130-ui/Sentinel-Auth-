package com.example.demo.Controller;


import com.example.demo.Entity.Organization;
import com.example.demo.Service.IOrganizationService;
import com.example.demo.response.R;
import com.github.pagehelper.PageInfo;
import org.aspectj.weaver.ast.Or;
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
@RestController
@RequestMapping("/organization")
public class OrganizationController {


    @Autowired
    private IOrganizationService organizationService;

    @GetMapping("/tree")
    public R<List<Organization>> getTree(){
        List<Organization> organization = organizationService.getOrgTree();
        return R.data(organization);
    }

    @PostMapping("/list")
    public R<PageInfo<Organization>> queryPageList(
            @RequestBody Organization organization,
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize){

        PageInfo<Organization> organizations =  organizationService.queryPageList(organization,pageNum,pageSize);
        return R.data(organizations);
    }


    @GetMapping("/list")
    public R<List<Organization>> queryAllList(){
        List<Organization> organizations = organizationService.list();
        return R.data(organizations);
    }

    @PostMapping("/add")
    public R<Void> add(@RequestBody Organization organization){
        organizationService.add(organization);
        return R.success("新增成功");
    }


    @PostMapping("update")
    public R<Void> update(@RequestBody Organization organization){
        organizationService.updateById(organization);
        return R.success("修改成功");
    }

    @DeleteMapping("delete/{id}")
    public R<Void> delete (@PathVariable Integer id){
        organizationService.removeById(id);
        return R.success("删除成功");
    }

    @GetMapping("/{id}")
    public R<Organization> getById(@PathVariable Integer id){
        return R.data(organizationService.getById(id));
    }





}
