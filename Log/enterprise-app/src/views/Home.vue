<template>
  <div class="home-container">
    <!-- 侧边栏 -->
    <aside class="sidebar">
      <div class="logo">
        <h3>企业端系统</h3>
      </div>
      <nav class="menu">
        <el-menu
          :default-active="activeMenu"
          class="el-menu-vertical-demo"
          router
          @select="handleMenuSelect"
        >
          <el-menu-item index="/home/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <span>仪表盘</span>
          </el-menu-item>
          <el-menu-item index="/home/settings">
            <el-icon><Setting /></el-icon>
            <span>企业设置</span>
          </el-menu-item>
          <el-menu-item index="/home/attendance-rule">
            <el-icon><Calendar /></el-icon>
            <span>考勤规则</span>
          </el-menu-item>
          <el-menu-item index="/home/salary-template">
            <el-icon><Money /></el-icon>
            <span>工资模板</span>
          </el-menu-item>
          <el-menu-item index="/home/employees">
            <el-icon><UserFilled /></el-icon>
            <span>员工管理</span>
          </el-menu-item>
          <el-menu-item index="/home/departments">
            <el-icon><OfficeBuilding /></el-icon>
            <span>部门管理</span>
          </el-menu-item>
        </el-menu>
      </nav>
    </aside>

    <!-- 主内容区 -->
    <main class="main-content">
      <!-- 顶部导航栏 -->
      <header class="header">
        <div class="header-left">
          <el-button type="text" @click="toggleSidebar">
            <el-icon><Menu /></el-icon>
          </el-button>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="user-info">
              <el-avatar size="small">
                <img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=professional%20business%20avatar&image_size=square" alt="头像" />
              </el-avatar>
              <span style="margin-left: 10px;">{{ userInfo.name || '企业管理员' }}</span>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- 内容区域 -->
      <div class="content">
        <router-view />
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { HomeFilled, Setting, Calendar, Money, UserFilled, OfficeBuilding, Menu, ArrowDown } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const isSidebarCollapsed = ref(false)
const userInfo = ref({ name: '企业管理员' })

const activeMenu = computed(() => {
  return route.path
})

const toggleSidebar = () => {
  isSidebarCollapsed.value = !isSidebarCollapsed.value
}

const handleMenuSelect = (key: string) => {
  router.push(key)
}

const handleLogout = () => {
  localStorage.removeItem('token')
  ElMessage.success('退出登录成功')
  router.push('/login')
}

onMounted(() => {
  // 这里可以获取用户信息
  // getUserInfo()
})
</script>

<style lang="less" scoped>
.home-container {
  display: flex;
  width: 100vw;
  height: 100vh;
  overflow: hidden;

  .sidebar {
    width: 200px;
    background: #303133;
    color: white;
    transition: width 0.3s ease;

    .logo {
      padding: 20px;
      text-align: center;
      border-bottom: 1px solid #404040;

      h3 {
        margin: 0;
        font-size: 18px;
        font-weight: bold;
      }
    }

    .menu {
      height: calc(100vh - 70px);

      :deep(.el-menu) {
        background: #303133;
        border-right: none;

        .el-menu-item {
          color: #ccc;

          &:hover,
          &.is-active {
            background: #409eff;
            color: white;
          }
        }
      }
    }
  }

  .main-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;

    .header {
      height: 60px;
      background: white;
      border-bottom: 1px solid #e4e7ed;
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 0 20px;

      .header-left {
        .el-button {
          margin-right: 20px;
        }
      }

      .header-right {
        .user-info {
          cursor: pointer;
          display: flex;
          align-items: center;
        }
      }
    }

    .content {
      flex: 1;
      padding: 20px;
      overflow-y: auto;
      background: #f5f7fa;
    }
  }
}
</style>
