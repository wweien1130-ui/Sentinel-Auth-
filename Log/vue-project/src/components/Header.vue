<template>
  <div class="header">
    <div class="header-menu">
      <div class="header-menu-item">
        <div class="header-title">后台管理系统</div>
        <span class="username" v-if="userStore.isLoggedIn">欢迎，{{ userStore.getUserInfo }}</span>
      </div>
      <div class="header-center">
        <!-- 日志筛选菜单 - 仅在日志页面显示 -->
        <div v-if="$route.path.includes('log')" class="log-filter-menu">
          <el-dropdown trigger="click" @command="handleFilterCommand">
            <el-button type="primary" plain>
              <span>日志筛选</span>
              <el-icon class="el-icon--right">
                <arrow-down />
              </el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="type">
                  <span>按操作类型筛选</span>
                  <el-select
                    v-model="logFilters.type"
                    placeholder="选择操作类型"
                    @change="applyFilter('type', $event)"
                    size="small"
                    style="margin-left: 10px; width: 120px;"
                  >
                    <el-option label="全部" value="" />
                    <el-option label="新增" value="create" />
                    <el-option label="修改" value="update" />
                    <el-option label="删除" value="delete" />
                    <el-option label="查询" value="select" />
                    <el-option label="登录" value="login" />
                    <el-option label="登出" value="logout" />
                  </el-select>
                </el-dropdown-item>

                <el-dropdown-item command="module">
                  <span>按操作模块筛选</span>
                  <el-select
                    v-model="logFilters.module"
                    placeholder="选择操作模块"
                    @change="applyFilter('module', $event)"
                    size="small"
                    style="margin-left: 10px; width: 120px;"
                  >
                    <el-option label="全部" value="" />
                    <el-option label="用户管理" value="user" />
                    <el-option label="组织管理" value="organization" />
                    <el-option label="系统设置" value="system" />
                    <el-option label="权限管理" value="permission" />
                    <el-option label="数据统计" value="statistics" />
                  </el-select>
                </el-dropdown-item>

                <el-dropdown-item command="status">
                  <span>按操作结果筛选</span>
                  <el-select
                    v-model="logFilters.status"
                    placeholder="选择操作结果"
                    @change="applyFilter('status', $event)"
                    size="small"
                    style="margin-left: 10px; width: 120px;"
                  >
                    <el-option label="全部" value="" />
                    <el-option label="成功" value="success" />
                    <el-option label="失败" value="failure" />
                  </el-select>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
      <div class="header-right">
        <el-button
          type="primary"
          @click="handleLogout"
          class="logout-btn"
          v-if="userStore.isLoggedIn"
        >
          退出登录
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox, ElDropdown, ElIcon } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/userStore'
import { logoutApu } from '@/api/Logout-api'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 日志筛选器 - 仅在日志相关页面使用
const logFilters = reactive({
  type: '',
  module: '',
  status: ''
})

// 处理筛选命令
const handleFilterCommand = (command: string) => {
  console.log(`选择了筛选类型: ${command}`)
}

// 应用筛选条件
const applyFilter = (filterType: string, value: string) => {
  logFilters[filterType] = value

  // 发送事件通知日志页面更新筛选条件
  window.dispatchEvent(new CustomEvent('logFilterChanged', {
    detail: { ...logFilters }
  }))
}

// 退出登录处理

// 退出登录处理
const handleLogout = async () => {
  try {
    const confirm = await ElMessageBox.confirm(
      '确定要退出登录吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    if (confirm) {
      // 先调用后端登出接口，记录日志
      try {
        await logoutApu.logout({})// 调用 /logout 接口
      } catch (e) {
        console.error('调用后端登出接口失败:', e)
      }

      // 使用Pinia store清除用户信息
      userStore.clearUser()

      ElMessage.success('退出登录成功')

      // 跳转到登录页面
      router.push('/login')
    }
  } catch (error) {
    // 用户点击取消
    console.log('用户取消退出登录')
  }
}

// 组件挂载时初始化用户信息
onMounted(() => {
  userStore.initUser()
})
</script>

<style lang="less" scoped>
// 引入全局样式变量
@import '../styles/style.less';

.header {
  height: @header--menu-height;
  background-color: @header-bg;
  color: @header-color-light;
  display: flex;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);

  .header-menu {
    flex: 1;
    display: flex;
    justify-content: space-between;
    align-items: center;

    .header-menu-item {
      display: flex;
      align-items: center;

      .header-title {
        font-size: @header--title-size;
        font-weight: bold;
        margin-right: 50px;

        &:hover {
          cursor: pointer;
        }
      }

      .username {
        font-size: 14px;
        color: @header-color-light;
        margin-left: 10px;
      }
    }

    .header-right {
      .logout-btn {
        background-color: transparent;
        border: 1px solid @header-color-light;
        color: @header-color-light;

        &:hover {
          background-color: rgba(255, 255, 255, 0.1);
          border-color: #fff;
        }
      }
    }
  }
}

</style>
