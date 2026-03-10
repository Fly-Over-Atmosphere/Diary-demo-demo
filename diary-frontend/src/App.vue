<template>
  <!-- 路由出口，所有页面都在这里渲染 -->
  <router-view />
</template>

<script setup>
// 根组件无需额外逻辑，路由全权控制页面渲染
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
body {
  background-color: #f5f7fa;
}
</style>
