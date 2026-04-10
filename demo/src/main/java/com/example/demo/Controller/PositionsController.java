package com.example.demo.Controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.Entity.Positions;
import com.example.demo.Service.IPositionsService;
import com.example.demo.response.R;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 职位表 前端控制器
 * </p>
 *
 * @author author
 * @since 2026-03-13
 */
@RestController
@RequestMapping("/org/position")
public class PositionsController {


    @Autowired
    private IPositionsService iPositionsService;

    @PostMapping("/list")
    public R<PageInfo<Positions>> list(
            @RequestBody Positions params,
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize){
        PageInfo<Positions> pageInfo = iPositionsService.queryPageList(params, pageNum, pageSize);
        return R.data(pageInfo);
    }

    @GetMapping("/all")
    public R<List<Positions>> all(){
        List<Positions> positions = iPositionsService.getAllPositions();
        return R.data(positions);
    }

    @PostMapping("/add")
    public R<Void> add(@RequestBody Positions params){

        LambdaQueryWrapper<Positions> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Positions::getCode, params.getCode());
        if(iPositionsService.getOne(queryWrapper) != null){
            return R.fail("职位编码已存在");
        }

        iPositionsService.save(params);
        return R.success("添加成功");
    }

    @PostMapping("/update")
    public R<Void> update(@RequestBody Positions params){
        iPositionsService.updateById(params);
        return R.success("更新成功");
    }

    @DeleteMapping("/delete/{id}")
    public R<Void> delete(@PathVariable Integer id){
        iPositionsService.removeById(id);
        return R.success("删除成功");
    }

    @DeleteMapping("/batchDelete")
    public R<Void> batchDelete(@RequestBody List<Integer> ids){

        iPositionsService.removeByIds(ids);
        return R.success("批量删除成功");
    }

    @GetMapping("/{id}")
    public R<List<Positions>> getById(@PathVariable Integer id){
        List<Positions> positions = iPositionsService.getByPositionId(id);
        return R.data(positions);
    }
}