package com.example.demo.Controller;


import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.DTO.UserDTO.UserAddDTO;
import com.example.demo.DTO.UserDTO.UserListDTO;
import com.example.demo.DTO.UserDTO.UserStatisticsDTO;
import com.example.demo.Entity.Roles;
import com.example.demo.Entity.Users;
import com.example.demo.Service.IUsersService;
import com.example.demo.response.R;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "用户管理", description = "用户信息的增删改查及头像上传管理")
@RestController
@RequestMapping("/user/list")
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
    @Operation(
        summary = "分页查询用户列表",
        description = "分页查询用户信息列表，支持多条件筛选",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = PageInfo.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @Parameters({
        @Parameter(name = "params", description = "查询条件", required = true),
        @Parameter(name = "pageNum", description = "页码", required = true),
        @Parameter(name = "pageSize", description = "每页数量", required = true)
    })
    @PostMapping("/list")
    public R<PageInfo<UserListDTO>>  queryPageList(
            @RequestBody Map<String,Object> params,
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize){

        PageInfo<UserListDTO> userListDTO = usersService.queryPageList(params,pageNum,pageSize);
        return R.data(userListDTO);
    }


    @Operation(
        summary = "新增用户（JSON格式）",
        description = "通过JSON格式新增用户信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "新增成功"),
            @ApiResponse(responseCode = "500", description = "新增失败")
        }
    )
    @Parameters({
        @Parameter(name = "userAddDTO", description = "用户信息", required = true)
    })
    @PostMapping(value = "/addWithAvatar", consumes = "application/json")
    public R<Void> addWithAvatar(@RequestBody UserAddDTO userAddDTO){
        usersService.addWithAvatar(userAddDTO);
        return R.success("添加成功");
    }



    @Operation(
        summary = "新增用户（表单格式）",
        description = "通过表单格式新增用户信息，支持头像上传",
        responses = {
            @ApiResponse(responseCode = "200", description = "新增成功"),
            @ApiResponse(responseCode = "500", description = "新增失败")
        }
    )
    @Parameters({
        @Parameter(name = "users", description = "用户信息JSON字符串", required = true),
        @Parameter(name = "file", description = "头像文件", required = false)
    })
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



    @Operation(
        summary = "更新用户（JSON格式）",
        description = "通过JSON格式更新用户信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "更新成功", 
                content = @Content(schema = @Schema(implementation = UserListDTO.class))),
            @ApiResponse(responseCode = "500", description = "更新失败")
        }
    )
    @Parameters({
        @Parameter(name = "userAddDTO", description = "用户信息", required = true)
    })
    @PostMapping(value = "/updateWithAvatar", consumes = "application/json")
    public R<UserListDTO>  updateWithAvatar(@RequestBody UserAddDTO userAddDTO){
        UserListDTO userListDTO = usersService.updateWithAvatar(userAddDTO);
        return R.data(userListDTO);
    }


    @Operation(
        summary = "更新用户（表单格式）",
        description = "通过表单格式更新用户信息，支持头像上传",
        responses = {
            @ApiResponse(responseCode = "200", description = "更新成功", 
                content = @Content(schema = @Schema(implementation = String.class))),
            @ApiResponse(responseCode = "500", description = "更新失败")
        }
    )
    @Parameters({
        @Parameter(name = "users", description = "用户信息JSON字符串", required = true),
        @Parameter(name = "file", description = "头像文件", required = false)
    })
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


    @Operation(
        summary = "删除用户",
        description = "根据ID删除指定的用户信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "删除成功", 
                content = @Content(schema = @Schema(implementation = UserListDTO.class))),
            @ApiResponse(responseCode = "500", description = "删除失败")
        }
    )
    @Parameters({
        @Parameter(name = "id", description = "用户ID", required = true)
    })
    @DeleteMapping("/delete/{id}")
    public R<UserListDTO>  deleteWithAvatar(@PathVariable Integer id){
        usersService.removeById((id));
        return R.success("删除成功");
    }


    @Operation(
        summary = "批量删除用户",
        description = "根据ID列表批量删除用户信息",
        responses = {
            @ApiResponse(responseCode = "200", description = "批量删除成功", 
                content = @Content(schema = @Schema(implementation = UserListDTO.class))),
            @ApiResponse(responseCode = "500", description = "批量删除失败")
        }
    )
    @Parameters({
        @Parameter(name = "ids", description = "用户ID列表", required = true)
    })
    @DeleteMapping("/batchDelete")
    public R<UserListDTO>  batchDelete(@RequestBody List<Integer> ids){
        usersService.removeByIds(ids);
        return R.success("批量删除成功");

    }


    @Operation(
        summary = "根据用户ID查询用户对应角色",
        description = "根据用户ID查询用户对应的角色",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = Roles.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @Parameters({
        @Parameter(name = "userId", description = "用户ID", required = true)
    })
    @GetMapping("/queryUserRoles/{userId}")
    public R<List<Roles>> queryUserRoles(@PathVariable Integer userId){
        return R.data(usersService.queryUserRoles(userId));
    }


    @PostMapping("/assignRoles/{userId}")
    public R<String> assignRoles(@PathVariable Integer userId, @RequestBody List<Integer> roleIds){
        usersService.assignRoles(userId, roleIds);
        return R.success("角色分配成功");
    }

    @Operation(
        summary = "获取用户统计数据",
        description = "获取用户相关的统计数据，包括总用户数、活跃用户数、角色数量、部门数量、职位数量、今日新增用户数、最近7天新增用户数和最近30天新增用户数",
        responses = {
            @ApiResponse(responseCode = "200", description = "查询成功", 
                content = @Content(schema = @Schema(implementation = UserStatisticsDTO.class))),
            @ApiResponse(responseCode = "500", description = "查询失败")
        }
    )
    @GetMapping("/statistics")
    public R<UserStatisticsDTO> getUserStatistics(){
        UserStatisticsDTO statistics = usersService.getUserStatistics();
        return R.data(statistics);
    }


    @Tag(name = "员工端-用户信息",description = "获取当前登录用户信息")
    @GetMapping("/info")
    public R<Users> getCurrentUserInfo(){
        long l = Long.parseLong(StpUtil.getLoginIdAsString());
        Users users = usersService.getById(l);
        return R.data(users);
    }




}