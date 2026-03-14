package com.example.demo.Service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.Entity.Organization;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * <p>
 * 组织服务类
 * </p>
 *
 * @author author
 * @since 2026-03-12
 */
public interface IOrganizationService extends IService<Organization> {
    
    /**
     * 获取组织树形结构
     */
    List<Organization> getOrgTree();


    PageInfo<Organization> queryPageList(Organization organization, Integer pageNum, Integer pageSize);

    void add(Organization organization);
}