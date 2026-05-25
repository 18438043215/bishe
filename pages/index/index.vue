<template>
  <view class="container">
    <view class="header">
      <text class="title">WMS 智能充电网络</text>
      <text class="subtitle">Peak-Valley Pricing Engine</text>
    </view>

    <view class="radar-box">
      <view class="radar-circle">
        <view class="scan-btn" @click="handleScan">
          <uni-icons type="scan" size="50" color="#ffffff"></uni-icons>
          <text class="btn-text">扫码充电</text>
        </view>
      </view>
    </view>
    
    <view class="scan-result" v-if="scanResult">
      <text>当前电桩: {{ scanResult }}</text>
    </view>

    <view class="footer-tips">
      <text>🔋 支持工业级 60kW 直流快充</text>

	  <view class="footer-tips">
  
  <view class="button-group">
     <button class="order-btn" @click="goOrderList" type="default" size="mini" plain>充电账本</button>
     <button class="wallet-btn" @click="goWallet" type="default" size="mini" plain>充值中心</button>
  </view>
</view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'

const goWallet = () => {
  uni.navigateTo({
    url: '/pages/wallet/wallet'
  })
}
// 假设你的后端跑在本机
const BASE_URL = 'http://localhost:8080'

// 响应式变量，用于页面展示
const scanResult = ref('')

/**
 * 📑 跳转到订单列表页
 */
const goOrderList = () => {
  uni.navigateTo({
    url: '/pages/order-list/order-list'
  })
}

/**
 * 📸 唤起微信扫一扫 (融合了你的强悍防御逻辑)
 */
const handleScan = () => {
  // 1. 拦截未登录用户
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.showToast({ title: '请先登录后扫码！', icon: 'none' })
    return
  }

  // 2. 发起扫码
  uni.scanCode({
    onlyFromCamera: false,
    scanType: ['qrCode'],
    success: (res) => {
      let rawResult = res.result
      let finalPileCode = rawResult
      
      // 🧠 你的优秀逻辑：兼容带网址的二维码
      if (rawResult.includes('pileCode=')) {
        finalPileCode = rawResult.split('pileCode=')[1].split('&')[0]
      }
      
      scanResult.value = finalPileCode
      console.log('解析成功，纯净桩号：', finalPileCode)
      
      // 3. 扫码成功，立即发射请求
      startRealCharging(finalPileCode, token)
    },
    fail: (err) => {
      console.log('用户取消扫码', err)
    }
  })
}

/**
 * 🚀 调用后端的 /orders/start 接口
 */
const startRealCharging = (pileCode, token) => {
  uni.showLoading({ title: '正在连接电桩...' })
  
  uni.request({
    url: `${BASE_URL}/orders/start`,
    method: 'POST',
    header: { 'Authorization': token },
    data: { pileCode },
    success: (res) => {
      uni.hideLoading()
      
      // 兼容多种成功状态码
      if (res.data.code === 200 || res.data.code === 1 || res.data.code === 0) {
        uni.showToast({ title: '通电成功！', icon: 'success' })
        
        // 🧠 你的优秀逻辑：正则精准提取订单号
        const fullMsg = res.data.data || ''
        const match = fullMsg.match(/ORD\d+/)
        const extractedOrderNo = match ? match[0] : ''
        
        // 同步存一份到本地缓存，双重保险
        if (extractedOrderNo) {
          uni.setStorageSync('currentOrderNo', extractedOrderNo)
        }

        // 🚀 延迟 1 秒后，携带订单号跳转到实况大厅！
        setTimeout(() => {
          uni.navigateTo({
            url: `/pages/charging/charging?orderNo=${extractedOrderNo}`,
            fail: (err) => {
              console.error('跳转失败：', err)
              // 补充提示，防止页面路径不对导致没反应
              uni.showToast({ title: '尚未创建充电详情页', icon: 'none'})
            }
          })
        }, 1000)
        
      } else {
        // 报错拦截
        uni.showModal({ 
          title: '启动失败', 
          content: res.data.msg || '电桩状态异常', 
          showCancel: false 
        })
      }
    },
    fail: () => {
      uni.hideLoading()
      uni.showToast({ title: '网络异常，请检查后端', icon: 'none' })
    }
  })
}
</script>

<style scoped>
.container {
  height: 100vh;
  background-color: #0f172a; 
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: space-between;
  padding: 60px 20px;
}

.header {
  text-align: center;
}

.title {
  font-size: 28px;
  font-weight: bold;
  color: #38bdf8;
  letter-spacing: 2px;
  display: block;
}

.subtitle {
  font-size: 14px;
  color: #94a3b8;
  margin-top: 8px;
}

/* 🟢 雷达呼吸灯特效 */
.radar-box {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.radar-circle {
  width: 240px;
  height: 240px;
  border-radius: 50%;
  background: rgba(56, 189, 248, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 0 30px rgba(56, 189, 248, 0.2);
  animation: breathe 3s infinite ease-in-out;
}

@keyframes breathe {
  0% { transform: scale(1); box-shadow: 0 0 20px rgba(56, 189, 248, 0.2); }
  50% { transform: scale(1.1); box-shadow: 0 0 50px rgba(56, 189, 248, 0.6); }
  100% { transform: scale(1); box-shadow: 0 0 20px rgba(56, 189, 248, 0.2); }
}

.scan-btn {
  width: 160px;
  height: 160px;
  border-radius: 50%;
  background: linear-gradient(135deg, #0ea5e9, #2563eb);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10px 25px rgba(37, 99, 235, 0.5);
  transition: transform 0.1s;
}

.scan-btn:active {
  transform: scale(0.95);
}

.btn-text {
  color: #ffffff;
  font-size: 18px;
  font-weight: bold;
  margin-top: 10px;
}

.scan-result {
  color: #4ade80;
  font-size: 16px;
  margin-top: 20px;
}

.footer-tips {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #475569;
  font-size: 12px;
  line-height: 2;
}

.order-btn {
  margin-top: 15px;
  border-color: #38bdf8;
  color: #38bdf8;
  background-color: transparent;
}
</style>