package com.example.demo.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.Entity.Departments;
import com.example.demo.Entity.Positions;
import com.example.demo.Mapper.DepartmentsMapper;
import com.example.demo.Mapper.PositionsMapper;
import com.example.demo.Service.IPositionsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 职位表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-03-13
 */
@Service
public class PositionsServiceImpl extends ServiceImpl<PositionsMapper, Positions> implements IPositionsService {


    @Autowired
    private PositionsMapper positionsMapper;



    @Override
    public PageInfo<Positions> queryPageList(Positions params, Integer pageNum, Integer pageSize) {

        PageHelper.startPage(pageNum, pageSize);
        List<Positions> p =  positionsMapper.selectPositionWithDepartment(params);
        return new PageInfo<>(p);
    }

    @Override
    public List<Positions> getAllPositions() {
        return positionsMapper.selectAllPositions();
    }

    @Override
    public List<Positions> getByPositionId(Integer id) {
        return positionsMapper.selectList(new LambdaQueryWrapper<Positions>().eq(Positions::getId, id));
    }
}
