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


        <el-footer>
          <div class="footer-content">
            <div class="footer-info">
              <div class="footer-logo">后台管理系统</div>
              <div class="footer-links">
                <a href="#" class="footer-link">关于我们</a>
                <a href="#" class="footer-link">联系我们</a>
                <a href="#" class="footer-link">隐私政策</a>
                <a href="#" class="footer-link">服务条款</a>
              </div>
              <div class="footer-copyright">
                © 2024 后台管理系统. 版权所有.
                <span class="footer-version">v1.0.0</span>
              </div>
            </div>
          </div>
        </el-footer>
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
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.el-container {
  flex: 1;
  overflow: hidden;
}

.el-aside {
  height: calc(100vh - 90px); /* 减去header的高度 */
  background-color: #001529;
  overflow-y: auto;
}

.el-main {
  padding: 20px;
  background-color: #f5f7fa;
  overflow-y: auto;
}

.el-footer {
  height: 120px !important;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  border-top: 1px solid #e5e5e5;
  flex-shrink: 0; /* 防止footer被压缩 */
}

.footer-content {
  width: 100%;
  text-align: center;
  padding: 20px 0;
}

.footer-info {
  max-width: 800px;
  margin: 0 auto;
}

.footer-logo {
  font-size: 18px;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 12px;
}

.footer-links {
  margin-bottom: 12px;
}

.footer-link {
  color: #42b983;
  text-decoration: none;
  margin: 0 15px;
  font-size: 14px;
  transition: color 0.3s;
}

.footer-link:hover {
  color: #35495e;
  text-decoration: underline;
}

.footer-copyright {
  color: #7f8c8d;
  font-size: 13px;
  margin-top: 10px;
}

.footer-version {
  color: #42b983;
  font-weight: bold;
}
</style>
