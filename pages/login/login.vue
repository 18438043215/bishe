<template>
  <view class="page-container">
    <view class="header-section">
      <view class="logo-placeholder">⚡</view>
      <text class="app-title">HUST 充电网络</text>
      <text class="app-subtitle">欢迎使用智能充电服务</text>
    </view>

    <view class="form-section">
      <view class="tab-bar">
        <view :class="['tab-item', isLogin ? 'tab-active' : '']" @click="isLogin = true">
          <text>快捷登录</text>
          <view class="tab-line" v-show="isLogin"></view>
        </view>
        <view :class="['tab-item', !isLogin ? 'tab-active' : '']" @click="isLogin = false">
          <text>注册账号</text>
          <view class="tab-line" v-show="!isLogin"></view>
        </view>
      </view>

      <view class="form-body">
        <view class="input-wrap">
          <text class="input-label">账号</text>
          <input class="real-input" type="text" v-model="formData.id" placeholder="请输入手机号" placeholder-class="ph-color"/>
        </view>
        
        <view class="input-wrap">
          <text class="input-label">密码</text>
          <input class="real-input" password v-model="formData.password" placeholder="请输入登录密码" placeholder-class="ph-color"/>
        </view>
        
        <view class="input-wrap" v-if="!isLogin">
          <text class="input-label">身份</text>
          <picker class="role-picker" @change="bindRoleChange" :value="roleIndex" :range="roleArray">
            <view class="picker-inner">
              <text :class="['picker-text', formData.role !== null ? 'selected' : '']">
                {{ roleArray[roleIndex] }}
              </text>
              <uni-icons type="right" size="16" color="#5D7285"></uni-icons>
            </view>
          </picker>
        </view>
      </view>

      <button class="primary-btn" :loading="loading" :disabled="loading" @click="handleSubmit">
        {{ isLogin ? '登录' : '注册并登录' }}
      </button>

      <view class="agreement-box" v-if="isLogin">
        <text class="agreement-text">登录即代表您同意《用户服务协议》与《隐私政策》</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'

const isLogin = ref(true)
const loading = ref(false)
const roleArray = ['普通车主', '充电站站长']
const roleIndex = ref(0) 

const formData = reactive({
  id: '',
  password: '',
  role: 0
})

const bindRoleChange = (e) => {
  roleIndex.value = e.detail.value
  formData.role = parseInt(e.detail.value)
}

const handleSubmit = () => {
  if (!formData.id || !formData.password) {
    uni.showToast({ title: '请输入完整的账号和密码', icon: 'none' })
    return
  }
  
  loading.value = true
  const url = isLogin.value ? 'http://localhost:8080/user/login' : 'http://localhost:8080/user/register'
  
  uni.request({
    url: url,
    method: 'POST',
    data: formData,
    success: (res) => {
      loading.value = false
      if (res.data.code === 200 || res.data.code === 1) {
        if (isLogin.value) {
          uni.setStorageSync('token', res.data.data.token)
          uni.showToast({ title: '登录成功', icon: 'success' })
          
          setTimeout(() => {
            uni.reLaunch({ url: '/pages/index/index' })
          }, 1000)
        } else {
          uni.showToast({ title: '注册成功', icon: 'success' })
          isLogin.value = true
        }
      } else {
        uni.showToast({ title: res.data.msg || '操作失败，请重试', icon: 'none' })
      }
    },
    fail: () => {
      loading.value = false
      uni.showToast({ title: '网络连接失败', icon: 'none' })
    }
  })
}
</script>

<style scoped>
/* 🌌 商业级深蓝夜间模式底色 */
.page-container { 
  min-height: 100vh; 
  background-color: #0B192C; /* 高级深海蓝 */
  padding: 0 30px; 
  display: flex; 
  flex-direction: column; 
  box-sizing: border-box;
}

/* 顶部信息区 */
.header-section {
  margin-top: 80px;
  margin-bottom: 50px;
  display: flex;
  flex-direction: column;
}
.logo-placeholder {
  width: 64px;
  height: 64px;
  background-color: rgba(7, 193, 96, 0.1); /* 幽暗的绿色光晕 */
  color: #07c160;
  border-radius: 16px;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 32px;
  margin-bottom: 20px;
}
.app-title {
  font-size: 28px;
  font-weight: 600;
  color: #FFFFFF; /* 适配深色背景的反白文字 */
  margin-bottom: 8px;
}
.app-subtitle {
  font-size: 15px;
  color: #8BA0B2; /* 护眼灰蓝色 */
}

/* 表单主体 */
.form-section {
  width: 100%;
}

/* 商业级 Tab 设计 */
.tab-bar {
  display: flex;
  margin-bottom: 30px;
}
.tab-item {
  margin-right: 30px;
  font-size: 18px;
  color: #5D7285; /* 未选中时的暗蓝色 */
  position: relative;
  padding-bottom: 10px;
  transition: all 0.3s;
}
.tab-active {
  color: #FFFFFF;
  font-weight: 600;
  font-size: 20px;
}
.tab-line {
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 4px;
  background-color: #07c160; /* 保持官方绿作为点缀色 */
  border-radius: 2px;
}

/* 标准输入框组件 */
.form-body {
  margin-bottom: 40px;
}
.input-wrap {
  display: flex;
  align-items: center;
  border-bottom: 1px solid #1A2D42; /* 深蓝背景下的分割线 */
  padding: 15px 0;
  margin-bottom: 10px;
  transition: border-color 0.3s;
}
.input-wrap:focus-within {
  border-bottom: 1px solid #07c160; /* 聚焦时亮起绿线 */
}
.input-label {
  width: 60px;
  font-size: 16px;
  color: #E2E8F0;
  font-weight: 500;
}
.real-input {
  flex: 1;
  height: 30px;
  font-size: 16px;
  color: #FFFFFF;
}
.ph-color {
  color: #475B6E; /* 暗色提示文案 */
}

/* 下拉选择器 */
.role-picker {
  flex: 1;
}
.picker-inner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 30px;
}
.picker-text {
  font-size: 16px;
  color: #FFFFFF;
}

/* 核心操作按钮 */
.primary-btn {
  background-color: #07c160; /* 维持原生主色调，对比度极高 */
  color: #ffffff;
  font-size: 17px;
  font-weight: 500;
  height: 50px;
  line-height: 50px;
  border-radius: 8px; /* 标准商业圆角 */
  margin-top: 10px;
  box-shadow: 0 4px 12px rgba(7, 193, 96, 0.2); /* 微光阴影 */
}
.primary-btn::after {
  border: none;
}
.primary-btn[disabled] {
  background-color: #1A3F2C !important; /* 深度融合背景的禁用态 */
  color: #4A6E5A !important;
  box-shadow: none;
}

/* 底部协议 */
.agreement-box {
  margin-top: 20px;
  text-align: center;
}
.agreement-text {
  font-size: 12px;
  color: #475B6E;
}
</style>