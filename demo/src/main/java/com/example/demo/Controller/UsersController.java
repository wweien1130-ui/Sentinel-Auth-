package com.example.demo.Controller;


import com.example.demo.DTO.UserDTO.UserAddDTO;
import com.example.demo.DTO.UserDTO.UserListDTO;
import com.example.demo.Service.IUsersService;
import com.example.demo.response.R;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 用户表 前端控制器
 * </p>
 *
 * @author author
 * @since 2026-03-10
 */
@RestController
@RequestMapping("/users")
public class UsersController {

    @Autowired
    private IUsersService usersService;


    /**
     * 获取用户列表（分页查询）
     * @param params 查询条件
     * @param pageNum 页码（前端固定传递）
     * @param pageSize 每页大小（前端固定传递）
     * @returns R<PageInfo<List<users>>>
     */
    @PostMapping("/list")
    public R<PageInfo<UserListDTO>>  queryPageList(
            @RequestBody Map<String,Object> params,
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize){

        PageInfo<UserListDTO> userListDTO = usersService.queryPageList(params,pageNum,pageSize);
        return R.data(userListDTO);
    }


    @PostMapping(value = "/addWithAvatar", consumes = "application/json")
    public R<Void> addWithAvatar(@RequestBody UserAddDTO userAddDTO){
        usersService.addWithAvatar(userAddDTO);
        return R.success("添加成功");
    }



    @PostMapping(value = "/addWithAvatar", consumes = "multipart/form-data")
    public R<Void> addWithAvatarAndFile(@RequestParam("users")String usersJson,
                                 @RequestParam(value = "file",required = false)
                                 MultipartFile file) throws Exception {
        //解析用户信息JSON
        ObjectMapper objectMapper = new ObjectMapper();
        UserAddDTO userAddDTO = objectMapper.readValue(usersJson,UserAddDTO.class);

        String avatarUrl = null;
        //如果有头像文件上传，则处理文件
        if(file != null && !file.isEmpty()){
            //上传头像到OSS
            avatarUrl = usersService.uploadAvatar(file);
        }

        //设置头像URL
        userAddDTO.setHeadurl(avatarUrl);

        //添加用户
        usersService.addWithAvatar(userAddDTO);

        return R.success("添加成功");
    }



    @PostMapping(value = "/updateWithAvatar", consumes = "application/json")
    public R<UserListDTO>  updateWithAvatar(@RequestBody UserAddDTO userAddDTO){
        UserListDTO userListDTO = usersService.updateWithAvatar(userAddDTO);
        return R.data(userListDTO);
    }


    @PostMapping(value = "/updateWithAvatar", consumes = "multipart/form-data")
    public R<String> updateWithAvatarAndFile(@RequestParam("users")String usersJson,
                                 @RequestParam(value = "file",required = false)
                                 MultipartFile file) throws Exception {


        //解析用户信息JSON
        ObjectMapper objectMapper = new ObjectMapper();
        UserAddDTO userAddDTO = objectMapper.readValue(usersJson,UserAddDTO.class);

        String avatarUrl = null;
        //如果有头像文件上传，则处理文件
        if(file != null && !file.isEmpty()){
            //上传头像到OSS
            avatarUrl = usersService.uploadAvatar(file);
        }

        //设置头像URL
        userAddDTO.setHeadurl(avatarUrl);

        //更新用户
        usersService.updateWithAvatar(userAddDTO);

        return R.success("更新成功");
    }


    @DeleteMapping("/delete/{id}")
    public R<UserListDTO>  deleteWithAvatar(@PathVariable Integer id){
        usersService.removeById((id));
        return R.success("删除成功");
    }


    @DeleteMapping("/batchDelete")
    public R<UserListDTO>  batchDelete(@RequestBody List<Integer> ids){
        usersService.removeByIds(ids);
        return R.success("批量删除成功");

    }





}