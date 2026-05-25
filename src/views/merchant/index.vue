<template>
  <div class="auth-container">
    <el-card class="auth-card">
      <div class="auth-header">
        <h2>🔋 智充云 - 运营平台</h2>
      </div>

      <el-tabs v-model="activeRole" stretch>
        <el-tab-pane label="个人车主" name="user" />
        <el-tab-pane label="电站商家" name="merchant" />
        <el-tab-pane label="系统管理" name="admin" />
      </el-tabs>

      <el-form v-if="isLogin" class="mt-4">
        <el-form-item>
          <el-input v-model="form.id" placeholder="请输入账号ID" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-button type="primary" @click="doLogin" class="w-full">立即登录</el-button>
        <div class="auth-footer">
          <el-link @click="isLogin = false" underline="false">没有账号？去注册</el-link>
        </div>
      </el-form>

      <el-form v-else class="mt-4">
        <el-form-item>
          <el-input v-model="form.username" placeholder="设置用户名" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="设置密码" show-password />
        </el-form-item>
        <el-button type="success" @click="doRegister" class="w-full">立即注册</el-button>
        <div class="auth-footer">
          <el-link @click="isLogin = true" underline="false">已有账号，去登录</el-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()
const isLogin = ref(true)
const activeRole = ref('admin')
const form = reactive({ id: '', password: '', username: '' })

const doLogin = async () => {
  console.log("🚀 准备发送登录请求...")
  if (!form.id || !form.password) {
    return ElMessage.warning('请填写ID和密码')
  }

  try {
    // 🛠️ 核心：发送 JSON Body 格式
    const res = await axios.post('http://localhost:8080/user/login', {
      id: form.id,
      password: form.password
    })

    console.log("✅ 后端返回结果：", res.data)

    if (res.data.code === 200 || res.data.code === 1) {
      localStorage.setItem('token', res.data.data.token)
      localStorage.setItem('userRole', res.data.data.role)
      
      ElMessage.success('登录成功！')
      // 跳转到大屏
      router.push('/admin/dashboard')
    } else {
      ElMessage.error(res.data.msg || '登录失败')
    }
  } catch (err) {
    console.error("💥 请求爆炸：", err)
    ElMessage.error('网络错误或后端未启动')
  }
}
</script>

<style scoped>
.auth-container { height: 100vh; display: flex; justify-content: center; align-items: center; background: #2d3a4b; }
.auth-card { width: 400px; border-radius: 12px; }
.auth-header { text-align: center; margin-bottom: 20px; }
.w-full { width: 100%; }
.mt-4 { margin-top: 20px; }
.auth-footer { margin-top: 15px; text-align: center; }
</style>