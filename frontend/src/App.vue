<template>
  <div v-if="$route.path === '/login' || $route.path === '/register'">
    <router-view />
  </div>
  <div v-else class="app-layout">
    <SideDecorations />
    <NavBar />
    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import NavBar from './components/NavBar.vue'
import SideDecorations from './components/SideDecorations.vue'
</script>

<style>
*,
*::before,
*::after {
  box-sizing: border-box;
}

body {
  margin: 0;
  background: #f7f3ef;
  color: #3d322b;
  font-family: 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

.app-layout {
  position: relative;
  min-height: 100vh;
}

.main-content {
  position: relative;
  z-index: 1;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px 80px;
}

@media (max-width: 1400px) {
  .main-content {
    max-width: 100%;
    padding: 0 16px 80px;
  }
}
</style>
