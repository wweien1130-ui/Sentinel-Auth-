package com.example.demo.Service.impl;

import com.example.demo.Entity.Positions;
import com.example.demo.Mapper.PositionsMapper;
import com.example.demo.Service.IPositionsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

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

}
