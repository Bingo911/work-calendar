<template>
  <el-container class="app-container">
    <el-header class="app-header">
      <div class="header-content">
        <h1>{{ appName }}</h1>
        <nav class="navbar">
          <router-link to="/calendar" class="nav-link">月历查询</router-link>
          <router-link to="/holiday-parse" class="nav-link">假期解析</router-link>
          <router-link to="/holiday-day" class="nav-link">节假日管理</router-link>
        </nav>
      </div>
    </el-header>
    <el-main class="app-main">
      <router-view />
    </el-main>
    <el-footer class="app-footer">
      <p>{{ appName }} v{{ version }}</p>
    </el-footer>
  </el-container>
</template>

<script setup lang="ts">
import { useAppStore } from '@/stores/app'

const appStore = useAppStore()
const { appName, version } = appStore
</script>

<style scoped>
.app-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.app-header {
  background-color: #409eff;
  color: white;
  padding: 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content h1 {
  margin: 0;
  font-size: 24px;
}

.navbar {
  display: flex;
  gap: 20px;
}

.nav-link {
  color: white;
  text-decoration: none;
  font-size: 16px;
  transition: opacity 0.3s;
}

.nav-link:hover {
  opacity: 0.8;
}

.nav-link.router-link-active {
  text-decoration: underline;
}

.app-main {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.app-footer {
  background-color: #f5f5f5;
  text-align: center;
  padding: 20px;
  border-top: 1px solid #ddd;
}

.app-footer p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    gap: 10px;
  }

  .navbar {
    gap: 10px;
    width: 100%;
    justify-content: flex-start;
  }

  .nav-link {
    font-size: 14px;
  }
}
</style>
