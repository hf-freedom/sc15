<template>
  <div class="app-container">
    <el-container>
      <el-header class="header">
        <div class="logo">
          <span class="title">物流系统</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          class="nav-menu"
          mode="horizontal"
          router
        >
          <el-menu-item index="/">
            <span>下单</span>
          </el-menu-item>
          <el-menu-item index="/orders">
            <span>订单列表</span>
          </el-menu-item>
          <el-menu-item index="/fee-calculate">
            <span>费用试算</span>
          </el-menu-item>
          <el-menu-item index="/trajectory">
            <span>物流轨迹</span>
          </el-menu-item>
          <el-sub-menu index="management">
            <template #title>
              <span>系统管理</span>
            </template>
            <el-menu-item index="/sites">
              <span>站点管理</span>
            </el-menu-item>
            <el-menu-item index="/couriers">
              <span>快递员管理</span>
            </el-menu-item>
            <el-menu-item index="/packages">
              <span>包裹管理</span>
            </el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

export default {
  name: 'App',
  setup() {
    const route = useRoute()
    
    const activeMenu = computed(() => {
      return route.path || '/'
    })

    return {
      activeMenu
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  background-color: #f5f7fa;
}

.app-container {
  min-height: 100vh;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 40px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.logo {
  display: flex;
  align-items: center;
  color: white;
  font-size: 24px;
  font-weight: bold;
}

.logo .title {
  margin-left: 10px;
}

.nav-menu {
  background-color: transparent;
  border-bottom: none;
}

.nav-menu .el-menu-item,
.nav-menu .el-sub-menu__title {
  color: rgba(255, 255, 255, 0.9);
  border-bottom: none;
}

.nav-menu .el-menu-item:hover,
.nav-menu .el-sub-menu__title:hover {
  background-color: rgba(255, 255, 255, 0.1);
  color: white;
}

.nav-menu .el-menu-item.is-active {
  background-color: rgba(255, 255, 255, 0.2);
  color: white;
  border-bottom: 2px solid white;
}

.nav-menu .el-menu--popup {
  background-color: #667eea;
}

.nav-menu .el-menu--popup .el-menu-item {
  color: rgba(255, 255, 255, 0.9);
}

.nav-menu .el-menu--popup .el-menu-item:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.main {
  padding: 20px;
  background-color: #f5f7fa;
}

.el-card {
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}
</style>
