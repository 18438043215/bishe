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
          <el-input v-model="form.id" placeholder="请输入账号ID" prefix-icon="User" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-button type="primary" @click="doLogin" class="w-full">立即登录</el-button>
        <div class="auth-footer">
          <el-link @click="isLogin = false" :underline="false">没有账号？去注册</el-link>       
           </div>
      </el-form>

     <el-form v-else class="mt-4" label-position="top">
    
        <el-form-item label="设置用户名">
          <el-input v-model="form.username" placeholder="设置用户名" prefix-icon="Edit" />
        </el-form-item>
        <el-form-item label="设置密码">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="form.rePassword" type="password" placeholder="请再次输入密码" prefix-icon="Check" show-password />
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
import { ElMessage } from 'element-plus' // 🌟 必须引入这个，否则登录弹窗报错

const router = useRouter()
const isLogin = ref(true)
const activeRole = ref('admin') // 建议默认选管理员，方便你调试
const form = reactive({ 
  id: '', 
  password: '', 
  rePassword: '', // 🌟 新增确认密码
  username: '' 
})

const doLogin = async () => {
  if (!form.id || !form.password) {
    return ElMessage.warning('请填写 ID 和密码')
  }

  try {
    // 1. 登录前清理：防止上一个账号的残余信息干扰
    localStorage.removeItem('token')
    localStorage.removeItem('userRole')

    const res = await axios.post(`http://localhost:8080/user/login`, {
  id: form.id,
  password: form.password
})
    
    // 🌟 注意：这里的 res.data.data 对应的是你后端 Result.success(result) 里的那个 Map
    if (res.data.code === 200) {
      const { token, role } = res.data.data
      
      // 3. 存储凭证
      localStorage.setItem('token', token)
      localStorage.setItem('userRole', role)
      
      // 4. 根据真实角色跳转（0:车主, 1:商家, 2:总管）
      if (role === 2) {
        router.push('/admin/dashboard')
      } else if (role === 1) {
        router.push('/merchant')
      } else {
        router.push('/client')
      }
      
      ElMessage.success('登录成功，欢迎回来！')
    } else {
      ElMessage.error(res.data.msg || '登录失败，请检查账号密码')
    }
  } catch (err) {
    console.error(err)
    ElMessage.error('网络异常或后端服务未启动')
  }
}

const doRegister = async () => {
  console.log('👉 1. 成功进入注册函数');

  // 检查必填项
  if (!form.username || !form.password || !form.rePassword) {
    console.log('❌ 2. 被拦截：因为有表单没填完', form);
    return ElMessage.warning('请填写完整注册信息')
  }

  // 检查密码一致性
  if (form.password !== form.rePassword) {
    console.log('❌ 2. 被拦截：两次密码不一致');
    return ElMessage.error('两次输入的密码不一致！')
  }

  try {
    const roleType = activeRole.value;
    console.log('👉 3. 当前选中的角色是:', roleType);

    // 拦截管理员
    if (roleType === 'admin') {
      console.log('❌ 4. 被拦截：管理员禁止注册');
      return ElMessage.error('系统管理员账号需由内部分配！')
    }

    const roleMap = { 'user': 0, 'merchant': 1 };
    const roleNum = roleMap[roleType];
    
    console.log('👉 5. 准备发送给后端的数据:', { 
      username: form.username, 
      password: form.password, 
      role: roleNum 
    });

    // 发送请求
    const res = await axios.post(`http://localhost:8080/user/register`, {
      username: form.username,
      password: form.password,
      role: roleNum
    });

    console.log('✅ 6. 后端返回的响应:', res.data);

    if (res.data.code === 200) {
      ElMessage.success('注册成功，快去登录吧！')
      isLogin.value = true // 跳回登录页
      // 🌟 增加这三行：清理战场 + 贴心填入账号
      form.id = form.username // 把刚注册的用户名赋给登录账号框
      form.password = ''      // 清空密码，让用户自己重新输一遍确认
      form.rePassword = ''    // 清空确认密码
      
      isLogin.value = true // 跳回登录页
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (err) {
    console.error('💥 7. 请求直接爆炸了，报错信息:', err);
    ElMessage.error('网络错误或后端没开')
  }
}

</script>

<style scoped>
.auth-container { 
  height: 100vh; 
  display: flex; 
  justify-content: center; 
  align-items: center; 
  background: #2d3a4b; /* 暂时用深色背景，防止图片地址不对 */
}
.auth-card { width: 420px; border-radius: 12px; }
.auth-header { text-align: center; margin-bottom: 20px; }
.w-full { width: 100%; }
.mt-4 { margin-top: 20px; }
.auth-footer { margin-top: 15px; font-size: 14px; text-align: center; }
</style>