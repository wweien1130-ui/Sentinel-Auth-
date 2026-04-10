<template>
  <div class="left-menu">
    <!-- 菜单标题 -->
    <div class="menu-title">
      <el-icon><Menu /></el-icon>
      <span>系统菜单</span>
    </div>

    <!-- 主菜单 - 占满整个左侧区域 -->
    <el-menu
      default-active="1-1"
      class="el-menu-vertical"
      background-color="#001529"
      text-color="#fff"
      active-text-color="#1890ff"
      :collapse="false"
      router
      @select="handleMenuSelect"
    >
      <!-- 首页 -->
      <el-menu-item index="1-1" route="/index">
        <el-icon><HomeFilled /></el-icon>
        <template #title>首页</template>
      </el-menu-item>

      <!-- 组织管理 -->
      <el-sub-menu index="2">
        <template #title>
          <el-icon><OfficeBuilding /></el-icon>
          <span>组织管理</span>
        </template>
        <el-menu-item index="2-1" route="/org/organization">
          <el-icon><User /></el-icon>
          <span>组织架构</span>
        </el-menu-item>
        <el-menu-item index="2-2" route="/org/department">
          <el-icon><Suitcase /></el-icon>
          <span>部门管理</span>
        </el-menu-item>
        <el-menu-item index="2-3" route="/org/position">
          <el-icon><Position /></el-icon>
          <span>职位管理</span>
        </el-menu-item>
      </el-sub-menu>

      <!-- 用户管理 -->
      <el-sub-menu index="3">
        <template #title>
          <el-icon><UserFilled /></el-icon>
          <span>用户管理</span>
        </template>
        <el-menu-item index="3-1" route="/user/list">
          <el-icon><List /></el-icon>
          <span>用户列表</span>
        </el-menu-item>
<!--        <el-menu-item index="3-2" route="/user/add">-->
<!--          <el-icon><Plus /></el-icon>-->
<!--          <span>新增用户</span>-->
<!--        </el-menu-item>-->
        <el-menu-item index="3-3" route="/user/role">
          <el-icon><Lock /></el-icon>
          <span>角色管理</span>
        </el-menu-item>
        <el-menu-item index="3-4" route="/user/permission">
          <el-icon><Key /></el-icon>
          <span>权限设置</span>
        </el-menu-item>
        <el-menu-item index="3-5" route="/user/permission-manage">
          <el-icon><Setting /></el-icon>
          <span>权限管理</span>
        </el-menu-item>
      </el-sub-menu>

      <!-- 管理员信息 -->
      <el-sub-menu index="4">
        <template #title>
          <el-icon><Monitor /></el-icon>
          <span>管理员信息</span>
        </template>
        <el-menu-item index="4-1" route="/admin">
          <el-icon><User /></el-icon>
          <span>个人信息</span>
        </el-menu-item>
        <el-menu-item index="4-2" route="/admin/log">
          <el-icon><Document /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
        <el-menu-item index="4-3" route="/admin/security">
          <el-icon><Lock /></el-icon>
          <span>安全设置</span>
        </el-menu-item>
      </el-sub-menu>

      <!-- 系统设置 -->
      <el-sub-menu index="5">
        <template #title>
          <el-icon><Setting /></el-icon>
          <span>系统设置</span>
        </template>
        <el-menu-item index="5-1" route="/system/basic">
          <el-icon><Tools /></el-icon>
          <span>基础设置</span>
        </el-menu-item>
        <el-menu-item index="5-2" route="/system/backup">
          <el-icon><DataBoard /></el-icon>
          <span>数据备份</span>
        </el-menu-item>
        <el-menu-item index="5-3" route="/system/log">
          <el-icon><Notebook /></el-icon>
          <span>系统日志</span>
        </el-menu-item>
      </el-sub-menu>

      <!-- 数据统计 -->
      <el-menu-item index="6" route="/statistics">
        <el-icon><DataAnalysis /></el-icon>
        <template #title>数据统计</template>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script lang="ts" setup>
import {
  HomeFilled,
  UserFilled,
  Setting,
  Monitor,
  OfficeBuilding,
  User,
  Suitcase,
  Position,
  List,
  Plus,
  Lock,
  Key,
  Document,
  Tools,
  DataBoard,
  Notebook,
  DataAnalysis,
  Menu
} from '@element-plus/icons-vue'

const handleMenuSelect = (index: string, indexPath: string[]) => {
  console.log('菜单选择:', index, indexPath)
}
</script>

<style lang="less" scoped>
.left-menu {
  height: 100%; /* 改为100%以适应父容器 */
  background-color: #001529;
  display: flex;
  flex-direction: column;

  .menu-title {
    height: 64px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 16px;
    font-weight: bold;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    flex-shrink: 0; /* 防止标题被压缩 */

    .el-icon {
      margin-right: 8px;
      font-size: 18px;
    }
  }

  .el-menu-vertical {
    border-right: none;
    flex: 1; /* 占满剩余空间 */
    overflow-y: auto; /* 添加垂直滚动条 */
    width: 100% !important; /* 强制占满宽度 */

    .el-menu-item {
      height: 50px;
      line-height: 50px;
      margin: 0;
      border-radius: 0;
      width: 100%; /* 占满整个宽度 */

      &:hover {
        background-color: rgba(255, 255, 255, 0.1) !important;
      }

      &.is-active {
        background-color: #1890ff !important;
        color: #fff;
      }
    }

    .el-sub-menu {
      width: 100%; /* 占满整个宽度 */

      .el-sub-menu__title {
        height: 50px;
        line-height: 50px;
        width: 100%; /* 占满整个宽度 */

        &:hover {
          background-color: rgba(255, 255, 255, 0.1) !important;
        }
      }

      .el-menu {
        width: 100%; /* 子菜单也占满宽度 */

        .el-menu-item {
          width: 100%; /* 子菜单项占满宽度 */
        }
      }
    }
  }
}
</style>
