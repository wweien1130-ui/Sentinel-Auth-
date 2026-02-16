<template>
  <div class="common-layout">
           <Header></Header>

    <el-container>
      <el-aside width="200px"><LeftMenu></LeftMenu></el-aside>
      <el-container>
        <!-- <el-header>Header</el-header> -->
        <el-main>
            <!-- Main -->

    <div v-if="$route.path === '/index'" class="image-container">
              <img src="@/assets/images/login/index.9b226edb.png" alt="登录背景" class="login-image" />
            </div>
            <router-view></router-view>
        
        </el-main>

        
        <el-footer>Footer</el-footer>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import Header from '@/components/Header.vue'
import LeftMenu from '@/components/LeftMenu.vue'
</script>

<style scoped>
.image-container {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 20px;
}

.login-image {
  max-width: 100%;
  height: auto;
  max-height: 400px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.common-layout {
  height: 100%;
}

.el-main {
  padding: 20px;
}
</style>