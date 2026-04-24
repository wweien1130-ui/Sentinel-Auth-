<template>
  <div class="left-menu">
    <!-- 菜单标题 -->
    <div class="menu-title">
      <el-icon><Menu /></el-icon>
      <span>系统菜单</span>
    </div>

    <!-- 主菜单 -->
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
      <!-- 首页 - 所有人可见 -->
      <el-menu-item index="1-1" route="/index">
        <el-icon><HomeFilled /></el-icon>
        <template #title>首页</template>
      </el-menu-item>

      <!-- 用户设置 -->
      <el-sub-menu index="3" v-if="hasAnyPermission(['USER_SETTINGS', 'USER_LIST', 'USER_MANAGE', 'user:view', 'role:view', 'role:assignPermissions', 'PERMISSION_MANAGE', 'permission:edit'])">
        <template #title>
          <el-icon><UserFilled /></el-icon>
          <span>用户设置</span>
        </template>
        <!-- 用户列表 -->
        <el-menu-item index="3-1" route="/user/list" v-if="hasAnyPermission(['USER_LIST', 'USER_MANAGE', 'user:view'])">
          <el-icon><List /></el-icon>
          <span>用户列表</span>
        </el-menu-item>
        <!-- 角色管理 -->
        <el-menu-item index="3-2" route="/user/role" v-if="hasAnyPermission(['ROLE_MANAGE', 'role:view'])">
          <el-icon><Lock /></el-icon>
          <span>角色管理</span>
        </el-menu-item>
        <!-- 权限设置 -->
        <el-menu-item index="3-3" route="/user/permission" v-if="hasPermission('role:assignPermissions')">
          <el-icon><Key /></el-icon>
          <span>权限设置</span>
        </el-menu-item>
        <!-- 权限管理 -->
        <el-menu-item index="3-4" route="/user/permission-manage" v-if="hasAnyPermission(['PERMISSION_MANAGE', 'permission:edit'])">
          <el-icon><Setting /></el-icon>
          <span>权限管理</span>
        </el-menu-item>
      </el-sub-menu>

      <!-- 组织管理 -->
      <el-sub-menu index="2" v-if="hasAnyPermission(['ORG_ORG', 'ORG_DEPT', 'ORG_POSITION', 'org:view', 'dept:view', 'position:view'])">
        <template #title>
          <el-icon><OfficeBuilding /></el-icon>
          <span>组织管理</span>
        </template>
        <!-- 组织架构 -->
        <el-menu-item index="2-1" route="/org/organization" v-if="hasAnyPermission(['ORG_ORG', 'org:view'])">
          <el-icon><User /></el-icon>
          <span>组织架构</span>
        </el-menu-item>
        <!-- 部门管理 -->
        <el-menu-item index="2-2" route="/org/department" v-if="hasAnyPermission(['ORG_DEPT', 'dept:view'])">
          <el-icon><Suitcase /></el-icon>
          <span>部门管理</span>
        </el-menu-item>
        <!-- 职位管理 -->
        <el-menu-item index="2-3" route="/org/position" v-if="hasAnyPermission(['ORG_POSITION', 'position:view'])">
          <el-icon><Position /></el-icon>
          <span>职位管理</span>
        </el-menu-item>
      </el-sub-menu>

      <!-- 管理员信息 -->
      <el-sub-menu index="4" v-if="hasAnyPermission(['ADMIN_INFO', 'ADMIN_LOG', 'ADMIN_SECURITY', 'log:view', 'security:view'])">
        <template #title>
          <el-icon><Monitor /></el-icon>
          <span>管理员信息</span>
        </template>
        <el-menu-item index="4-1" route="/admin" v-if="hasAnyPermission(['ADMIN_INFO', 'log:view'])">
          <el-icon><User /></el-icon>
          <span>个人信息</span>
        </el-menu-item>
        <el-menu-item index="4-2" route="/admin/log" v-if="hasAnyPermission(['ADMIN_LOG', 'log:view'])">
          <el-icon><Document /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
        <el-menu-item index="4-3" route="/admin/security" v-if="hasAnyPermission(['ADMIN_SECURITY', 'security:view'])">
          <el-icon><Lock /></el-icon>
          <span>安全设置</span>
        </el-menu-item>
      </el-sub-menu>

      <!-- 系统设置 -->
      <el-sub-menu index="5" v-if="hasAnyPermission(['SYSTEM_BASIC', 'SYSTEM_BACKUP', 'SYSTEM_LOG', 'system:view', 'backup:view', 'syslog:view'])">
        <template #title>
          <el-icon><Setting /></el-icon>
          <span>系统设置</span>
        </template>
        <el-menu-item index="5-1" route="/system/basic" v-if="hasAnyPermission(['SYSTEM_BASIC', 'system:view'])">
          <el-icon><Tools /></el-icon>
          <span>基础设置</span>
        </el-menu-item>
        <el-menu-item index="5-2" route="/system/backup" v-if="hasAnyPermission(['SYSTEM_BACKUP', 'backup:view'])">
          <el-icon><DataBoard /></el-icon>
          <span>数据备份</span>
        </el-menu-item>
        <el-menu-item index="5-3" route="/system/log" v-if="hasAnyPermission(['SYSTEM_LOG', 'syslog:view'])">
          <el-icon><Notebook /></el-icon>
          <span>系统日志</span>
        </el-menu-item>
      </el-sub-menu>

      <!-- 数据统计 -->
      <el-menu-item index="6" route="/statistics" v-if="hasAnyPermission(['STATISTICS', 'STATS_ENTERPRISE', 'STATS_ATTENDANCE', 'STATS_SALARY', 'stats:view'])">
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
import { useUserStore } from '@/stores/userStore'

const userStore = useUserStore()

const hasPermission = (permission: string): boolean => {
  return userStore.hasPermission(permission)
}

const hasAnyPermission = (permissions: string[]): boolean => {
  return userStore.hasAnyPermission(permissions)
}

const handleMenuSelect = (index: string, indexPath: string[]) => {
  console.log('菜单选择:', index, indexPath)
}
</script>

<style lang="less" scoped>
.left-menu {
  height: 100%;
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
    flex-shrink: 0;

    .el-icon {
      margin-right: 8px;
      font-size: 18px;
    }
  }

  .el-menu-vertical {
    border-right: none;
    flex: 1;
    overflow-y: auto;
    width: 100% !important;

    .el-menu-item {
      height: 50px;
      line-height: 50px;
      margin: 0;
      border-radius: 0;
      width: 100%;

      &:hover {
        background-color: rgba(255, 255, 255, 0.1) !important;
      }

      &.is-active {
        background-color: #1890ff !important;
        color: #fff;
      }
    }

    .el-sub-menu {
      width: 100%;

      .el-sub-menu__title {
        height: 50px;
        line-height: 50px;
        width: 100%;

        &:hover {
          background-color: rgba(255, 255, 255, 0.1) !important;
        }
      }

      .el-menu {
        width: 100%;

        .el-menu-item {
          width: 100%;
        }
      }
    }
  }
}
</style>
