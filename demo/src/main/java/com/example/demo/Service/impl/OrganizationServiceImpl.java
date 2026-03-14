package com.example.demo.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.Entity.Organization;
import com.example.demo.Mapper.OrganizationMapper;
import com.example.demo.Service.IOrganizationService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.aspectj.weaver.ast.Or;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 组织服务实现类
 * </p>
 *
 * @author author
 * @since 2026-03-12
 */
@Service
public class OrganizationServiceImpl extends ServiceImpl<OrganizationMapper, Organization> implements IOrganizationService {

    @Autowired
    private OrganizationMapper organizationMapper;

    @Override
    public List<Organization> getOrgTree() {

        Map<Long, List<Organization>> Children = list().stream()
                .filter(p -> p.getParentId() != null && p.getParentId() != 0)
                .collect(Collectors.groupingBy(Organization::getParentId));

        List<Organization> rootOrganize = list().stream()
                .filter(p -> p.getParentId() == null || p.getParentId() == 0)
                .toList();

        for (Organization organization : rootOrganize) {
            getTree(organization,Children);
        }

        return rootOrganize;
    }

    @Override
    public PageInfo<Organization> queryPageList(Organization organization, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);
        LambdaQueryWrapper<Organization> queryWrapper = new LambdaQueryWrapper<>();
        if (organization.getName() != null && !organization.getName().isEmpty()) {
            queryWrapper.like(Organization::getName, organization.getName());
        }
        if (organization.getType() != null && !organization.getType().isEmpty()) {
            queryWrapper.like(Organization::getType, organization.getType());
        }
        if (organization.getLeader() != null && !organization.getLeader().isEmpty()) {
            queryWrapper.like(Organization::getLeader, organization.getLeader());
        }
        List<Organization> organizations = organizationMapper.selectList(queryWrapper);
        PageInfo<Organization> pageInfo = new PageInfo<>(organizations);
        pageInfo.setTotal(pageInfo.getTotal());
        return pageInfo;
    }

    @Override
    public void add(Organization organization) {
        organizationMapper.insert(organization);
    }


    /**
     * 递归获取权限树
     * **/
    private void getTree(Organization p, Map<Long, List<Organization>> children) {

        List<Organization> root = children.get(p.getId());

        if(root != null){
            p.setChildren(root);
            for (Organization organization : root) {
                getTree(organization,children);
            }
        }else {
            p.setChildren(new ArrayList<>());
        }

    }


}