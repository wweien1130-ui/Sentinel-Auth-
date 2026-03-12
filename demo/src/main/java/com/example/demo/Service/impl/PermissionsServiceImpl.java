package com.example.demo.Service.impl;

import com.example.demo.Entity.Permissions;
import com.example.demo.Mapper.PermissionsMapper;
import com.example.demo.Service.IPermissionsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 权限表 服务实现类
 * </p>
 *
 * @author author
 * @since 2026-03-11
 */
@Service
public class PermissionsServiceImpl extends ServiceImpl<PermissionsMapper, Permissions> implements IPermissionsService {

    @Autowired
    private PermissionsMapper permissionsMapper;

    @Override
    public List<Permissions> queryTreeList() {

        //构建parentId到子节点的映射关系
        Map<Long,List<Permissions>> childrenMap =
                list().stream()
                        .filter(p->p.getParentId() != null && p.getParentId() != 0)
                        .collect(Collectors.groupingBy(Permissions::getParentId));

        //获取所有的根节点
        List<Permissions> rootPermissions = list().stream()
                .filter(p -> p.getParentId() == null || p.getParentId() == 0)
                .toList();

        //构建树形结构
        for(Permissions p : rootPermissions){
            buildTreeWithMap(p,childrenMap);
        }


        return rootPermissions;
    }

    private void buildTreeWithMap(Permissions p, Map<Long, List<Permissions>> childrenMap) {
        List<Permissions> children = childrenMap.get(p.getId());
        if(children != null){
            p.setChildren(children);
            for(Permissions child : children){
                buildTreeWithMap(child,childrenMap);
            }
        }else{
            p.setChildren(new ArrayList<>());
        }
    }


    /**普通List集合递归构建权限树
     //将该集合进行汇总，通过stream流过滤获得其中的根节点的id，然后根据该根节点，查询是否有其他的子节点的父节点id是该根节点id，如果是，将该子节点融入该父节点存储
     //如果不是,则先循环遍历当前所有集合中的所有节点哪个的父节点是该根节点
     //然后继续查询除了根节点以外其他节点是否还有其对应的自己的子节点
     //当查询到子节点还有其孙节点，则通过递归函数，将该子节点的id通过stream流筛选其子节点中哪些的父节点id与该子节点的id是一样的，如果是一样的，则将该孙节点归入该子节点
     //当递归到最后发现到了孙孙节点再无其子节点，则也是先通过递归将此孙孙节点的id和结合传递给递归函数，然后通过stream流找当前集合中有谁的父节点id和该孙孙节点的id是一样的，
     //按理说此时应该没有谁的父节点id会和孙孙节点的id是一样的，那么此时stream流筛选获得到的集合则是空集合（找不到谁的父节点id和孙孙节点的id是一样的）
     //然后此时跳过了for循环，直接将该空集合返回到上一层的递归函数，那么此时就会将该空集合归入当前的孙孙节点对应的children，以此类推，最终不断地归入
     //然后就将所有的子节点归入父节点，然后最后根节点将其他所有子节点的父节点统一归入返回出去
     private List<Permissions> buildTree(List<Permissions> list) {
     List<Permissions> rootPermission = list.stream()
     .filter(p -> p.getParentId() == null || p.getParentId() == 0)
     .toList();

     for(Permissions p : rootPermission){
     p.setChildren(getChildren(p.getId(),list));
     }

     return rootPermission;
     }

     private List<Permissions> getChildren(Long id, List<Permissions> list) {
     List<Permissions> children = list.stream()
     .filter(p -> p.getParentId().equals(id))
     .toList();

     for(Permissions child : children){
     child.setChildren((getChildren(child.getId(),children)));
     }
     return children;
     }
     * **/



}
