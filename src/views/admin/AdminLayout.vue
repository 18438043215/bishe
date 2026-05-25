<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="aside">
      <div class="logo">智充云-总管后台</div>
      <el-menu
        active-text-color="#ffd04b"
        background-color="#304156"
        class="el-menu-vertical"
        :default-active="$route.path" 
        text-color="#fff"
        router
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataLine /></el-icon>
          <span>营收大屏</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/pile">
          <el-icon><Position /></el-icon>
          <span>电桩管理</span>
        </el-menu-item>
        
        </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>总管后台</el-breadcrumb-item>
            <el-breadcrumb-item>{{ $route.path === '/admin/dashboard' ? '营收大屏' : '系统管理' }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="el-dropdown-link userinfo">
              <el-avatar size="small" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" style="margin-right: 8px;" />
              管理员 (ID:999)
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided style="color: #F56C6C;">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view /> 
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
// 🌟 所有的 import 都乖乖排在最前面
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()

// 🌟 删掉了多余的 logout 函数，只保留这一个核心控制枢纽
const handleCommand = (command) => {
  if (command === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('userRole')
    ElMessage.success('已安全退出系统，期待您的下次访问！')
    router.push('/')
  } else if (command === 'profile') {
    ElMessage.info('个人中心模块正在火热开发中...')
  }
}
</script>

<style scoped>
/* 样式保持完美，无需修改 */
.layout-container { height: 100vh; }
.aside { background-color: #304156; transition: width 0.3s; }
.logo { height: 60px; line-height: 60px; text-align: center; color: #fff; font-weight: bold; font-size: 18px; border-bottom: 1px solid #1f2d3d; }
.header { background-color: #fff; display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #e6e6e6; }
.main { background-color: #f0f2f5; padding: 20px; }
/* 下拉菜单鼠标放上去会有个小手标志 */
.userinfo { cursor: pointer; display: flex; align-items: center; outline: none; }
</style>