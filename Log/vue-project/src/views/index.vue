<template>
  <div class="common-layout">
           <Header></Header>

    <el-container>
      <el-aside width="200px"><LeftMenu></LeftMenu></el-aside>
      <el-container>
        <!-- <el-header>Header</el-header> -->
        <el-main>
            <!-- Main -->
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
