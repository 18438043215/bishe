<template>
  <div style="padding: 50px; text-align: center;">
    <h1>🚗 欢迎来到车主端！</h1>
    <p>这里是寻找充电桩的地方...</p>
    <el-button type="danger" @click="logout">退出登录</el-button>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()

const logout = () => {
  localStorage.clear() // 清空令牌
  router.push('/') // 滚回登录页
}
</script>