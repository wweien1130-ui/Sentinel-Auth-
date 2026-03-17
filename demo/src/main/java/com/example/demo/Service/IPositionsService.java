package com.example.demo.Service;

import com.example.demo.Entity.Positions;
import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * <p>
 * 职位表 服务类
 * </p>
 *
 * @author author
 * @since 2026-03-13
 */
public interface IPositionsService extends IService<Positions> {

    PageInfo<Positions> queryPageList(Positions params, Integer pageNum, Integer pageSize);

    List<Positions> getAllPositions();

    List<Positions> getByPositionId(Integer id);
}
