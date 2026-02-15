<template>
    <div class="header">
        <div class="header-menu">
            <div class="header-menu-item">
               <div class="header-title">后台管理系统</div>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
// 组件逻辑可以在这里添加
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
  
  .header-title {
    font-size: @header--title-size;
    font-weight: bold;
    margin-right: 50px;
    
    &:hover {
      cursor: pointer;
    }
  }
  
  .header-menu {
    flex: 1;
  }
}
</style>