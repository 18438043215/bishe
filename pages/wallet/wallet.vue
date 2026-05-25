<template>
  <view class="container">
    <view class="balance-card">
      <text class="title">WMS 虚拟金库</text>
      <text class="label">当前可用余额 (元)</text>
      <view class="balance-box">
        <text class="currency">￥</text>
        <text class="amount">{{ currentBalance }}</text>
      </view>
    </view>

    <view class="recharge-section">
      <text class="section-title">请选择充值面额</text>
      <view class="grid-box">
        <view 
          v-for="(item, index) in amountList" 
          :key="index"
          :class="['grid-item', selectedAmount === item ? 'active' : '']"
          @click="selectedAmount = item"
        >
          <text class="item-text">{{ item }} 元</text>
          <text class="item-discount" v-if="item >= 100">赠 积分</text>
        </view>
      </view>
    </view>

    <view class="pay-method">
      <text class="section-title">支付方式</text>
      <view class="method-item">
        <view class="method-left">
          <uni-icons type="weixin" size="24" color="#10b981"></uni-icons>
          <text class="method-name">微信支付 (推荐)</text>
        </view>
        <uni-icons type="checkbox-filled" size="24" color="#38bdf8"></uni-icons>
      </view>
    </view>

    <button class="pay-btn" @click="handleSimulatePay">
      确认支付 ￥{{ selectedAmount }}
    </button>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'

const BASE_URL = 'http://localhost:8080'

// 余额与充值金额状态
const currentBalance = ref('0.00')
const amountList = [30, 50, 100, 200]
const selectedAmount = ref(50) // 默认选中 50 元

onShow(() => {
  // 页面每次露脸，就去后端拉取最真实的余额！
  fetchRealBalance()
})

/**
 * 📡 雷达扫描：获取真实余额
 */
const fetchRealBalance = () => {
  const token = uni.getStorageSync('token')
  if (!token) return

  uni.request({
    url: `${BASE_URL}/user/balance`,
    method: 'GET',
    header: { 'Authorization': token },
    success: (res) => {
      if (res.data.code === 200) {
        // 把后端查到的真实金额刷到屏幕上
        currentBalance.value = res.data.data
      }
    }
  })
}

/**
 * 🎬 核心大戏：好莱坞式支付伪装特效
 */
const handleSimulatePay = () => {
  if (!selectedAmount.value) return

  // 1. 第一幕：伪装调起支付组件
  uni.showLoading({ title: '安全环境检测中...', mask: true })
  
  setTimeout(() => {
    uni.hideLoading()
    // 2. 第二幕：弹出原生输入密码框（模拟）
    uni.showModal({
      title: '请输入支付密码',
      content: '当前为模拟支付环境，请输入任意6位密码',
      editable: true, // 允许输入
      placeholderText: '******',
      success: (res) => {
        if (res.confirm) {
          // 3. 第三幕：密码验证通过，向后端发射真实充值请求！
          executeRealRecharge()
        } else {
          uni.showToast({ title: '已取消支付', icon: 'none' })
        }
      }
    })
  }, 800)
}

/**
 * 🚀 连接印钞机：真实更新数据库
 */
const executeRealRecharge = () => {
  uni.showLoading({ title: '区块链记账中...' })
  const token = uni.getStorageSync('token')

  uni.request({
    url: `${BASE_URL}/user/recharge`,
    method: 'POST',
    header: { 'Authorization': token },
    data: { amount: selectedAmount.value },
    success: (res) => {
      uni.hideLoading()
      if (res.data.code === 200) {
        // 充值成功，前端数字假装涨一下，显得真实
        const oldBalance = parseFloat(currentBalance.value)
        currentBalance.value = (oldBalance + selectedAmount.value).toFixed(2)
        
        uni.showToast({ title: '充值成功！', icon: 'success', duration: 2000 })
      } else {
        uni.showToast({ title: '充值失败', icon: 'error' })
      }
    },
    fail: () => {
      uni.hideLoading()
      uni.showToast({ title: '网络异常', icon: 'none' })
    }
  })
}
</script>

<style scoped>
.container {
  min-height: 100vh;
  background-color: #0f172a;
  padding: 20px;
}

/* 顶部金库卡片 */
.balance-card {
  background: linear-gradient(135deg, #1e293b, #0f172a);
  border: 1px solid #334155;
  border-radius: 16px;
  padding: 30px 20px;
  margin-bottom: 30px;
  box-shadow: 0 10px 20px rgba(0,0,0,0.3);
}
.title {
  color: #94a3b8;
  font-size: 14px;
  margin-bottom: 20px;
  display: block;
}
.label {
  color: #e2e8f0;
  font-size: 16px;
}
.balance-box {
  margin-top: 10px;
  color: #38bdf8;
  display: flex;
  align-items: baseline;
}
.currency { font-size: 24px; font-weight: bold; }
.amount { font-size: 48px; font-weight: bold; font-family: monospace; }

/* 充值面额区 */
.section-title {
  color: #f8fafc;
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 15px;
  display: block;
}
.grid-box {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  margin-bottom: 30px;
}
.grid-item {
  width: 45%;
  background-color: #1e293b;
  border: 2px solid #334155;
  border-radius: 10px;
  padding: 20px 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 15px;
  transition: all 0.2s;
}
.grid-item.active {
  border-color: #38bdf8;
  background-color: rgba(56, 189, 248, 0.1);
}
.item-text {
  color: #e2e8f0;
  font-size: 20px;
  font-weight: bold;
}
.item-discount {
  color: #ef4444;
  font-size: 12px;
  margin-top: 5px;
}

/* 支付方式 */
.pay-method {
  background-color: #1e293b;
  padding: 15px;
  border-radius: 10px;
  margin-bottom: 40px;
}
.method-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}
.method-left {
  display: flex;
  align-items: center;
}
.method-name {
  color: #e2e8f0;
  margin-left: 10px;
  font-size: 16px;
}

/* 底部按钮 */
.pay-btn {
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  color: white;
  border-radius: 25px;
  font-size: 18px;
  font-weight: bold;
  height: 50px;
  line-height: 50px;
  box-shadow: 0 5px 15px rgba(37, 99, 235, 0.4);
}
.pay-btn:active {
  transform: scale(0.98);
}
</style>