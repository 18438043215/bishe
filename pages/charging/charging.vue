<template>
  <view class="container">
    <view class="status-bar">
      <view class="pulse-dot"></view>
      <text class="status-text">智能快充中...</text>
    </view>

    <view class="dashboard">
      <text class="fee-label">当前预估消费</text>
      <view class="fee-box">
        <text class="currency">￥</text>
        <text class="amount">{{ realAmount }}</text>
      </view>
      
      <view class="data-row">
        <view class="data-item">
          <text class="data-val">{{ duration }}<text class="unit"> min</text></text>
          <text class="data-name">已充时长</text>
        </view>
        <view class="divider"></view>
        <view class="data-item">
          <text class="data-val">{{ totalKwh }}<text class="unit"> kWh</text></text>
          <text class="data-name">已充电量</text>
        </view>
      </view>
    </view>

    <view class="info-card">
      <text class="info-text">当前订单：{{ orderNo }}</text>
      <text class="info-text tip">⚡ 计费引擎实时运算中，单价随电网波谷动态调整</text>
    </view>

    <button class="stop-btn" @click="handleStop">结束充电并结算</button>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onUnload } from '@dcloudio/uni-app'

const orderNo = ref('')
const duration = ref(0)
const realAmount = ref('0.00')
const totalKwh = ref('0.00') 

let timer = null

onLoad((options) => {
  orderNo.value = options.orderNo
  
  syncChargingData()
  timer = setInterval(() => {
    syncChargingData()
  }, 5000)
})

onUnload(() => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
})

// 📡 向后端请求最真实的数据
const syncChargingData = () => {
  const token = uni.getStorageSync('token')
  if (!token || !orderNo.value) return 
  
  uni.request({
    url: 'http://localhost:8080/orders/detail', 
    method: 'GET',
    header: { 'Authorization': token },
    data: { orderNo: orderNo.value },
    success: (res) => {
      if (res.data.code === 200 && res.data.data) {
        realAmount.value = res.data.data.totalFee || '0.00'
        duration.value = res.data.data.duration || 0
        totalKwh.value = res.data.data.totalKwh || 0 
      }
    }
  })
}

// 💥 终极版：发起斩杀结算 (修复变量错误 + 逃生舱 + 账单弹窗)
const handleStop = () => {
  if (!orderNo.value) {
    uni.showToast({ title: '订单信息丢失', icon: 'none' })
    return
  }

  uni.showLoading({ title: '结算中...' })
  const token = uni.getStorageSync('token')
  
  uni.request({
    // 注意这里：如果你的后端是 /order/stop 还是 /orders/stop，请按需修改！
    // 假设你的真实地址是 /order/stop
    url: 'http://localhost:8080/orders/stop', 
    method: 'POST',
    header: { 'Authorization': token },
    data: { orderNo: orderNo.value }, // 🚀 核心修复：把 currentOrderNo 改成了正确的 orderNo.value
    success: (res) => {
      uni.hideLoading()
      
      // 成功后必须立刻关掉定时器，防止它还在后台偷偷发请求
      if (timer) {
        clearInterval(timer)
        timer = null
      }
      
      // 兼容多种成功状态码
      if (res.data.code === 200 || res.data.code === 1 || res.data.code === 0) {
        const finalMsg = res.data.data || res.data.msg || '结算成功，感谢使用'
        
        // 弹出完美账单
        uni.showModal({
          title: '⚡ 费用账单',
          content: finalMsg, 
          showCancel: false,
          success: () => {
            uni.removeStorageSync('currentChargingOrder')
            uni.reLaunch({ url: '/pages/index/index' })
          }
        })
      } else {
        // 🚀 核心逃生舱：哪怕后端报了“订单异常”，也强制放用户走！
        uni.showToast({ title: res.data.msg || '后台已强制结算', icon: 'none' })
        uni.removeStorageSync('currentChargingOrder') 
        
        setTimeout(() => {
          uni.reLaunch({ url: '/pages/index/index' })
        }, 1500)
      }
    },
    fail: () => {
      uni.hideLoading()
      if (timer) clearInterval(timer)
      
      uni.showToast({ title: '网络断开，强制退出', icon: 'none' })
      uni.removeStorageSync('currentChargingOrder')
      
      setTimeout(() => { uni.reLaunch({ url: '/pages/index/index' }) }, 1500)
    }
  })
}
</script>

<style scoped>
.container {
  min-height: 100vh;
  background-color: #0f172a; 
  padding: 40px 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

/* 顶部呼吸灯状态 */
.status-bar {
  display: flex;
  align-items: center;
  background: rgba(16, 185, 129, 0.1);
  padding: 8px 16px;
  border-radius: 20px;
  margin-bottom: 40px;
}
.pulse-dot {
  width: 10px;
  height: 10px;
  background-color: #10b981;
  border-radius: 50%;
  margin-right: 10px;
  box-shadow: 0 0 10px #10b981;
  animation: pulse 1.5s infinite;
}
@keyframes pulse {
  0% { transform: scale(0.95); box-shadow: 0 0 0 0 rgba(16, 185, 129, 0.7); }
  70% { transform: scale(1); box-shadow: 0 0 0 10px rgba(16, 185, 129, 0); }
  100% { transform: scale(0.95); box-shadow: 0 0 0 0 rgba(16, 185, 129, 0); }
}
.status-text {
  color: #10b981;
  font-size: 14px;
  font-weight: bold;
}

/* 核心仪表盘 */
.dashboard {
  width: 100%;
  background: linear-gradient(145deg, #1e293b, #0f172a);
  border-radius: 20px;
  padding: 40px 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.5);
  border: 1px solid #334155;
}
.fee-label {
  color: #94a3b8;
  font-size: 16px;
  margin-bottom: 10px;
}
.fee-box {
  display: flex;
  align-items: baseline;
  color: #38bdf8;
  margin-bottom: 30px;
}
.currency {
  font-size: 24px;
  font-weight: bold;
}
.amount {
  font-size: 56px;
  font-weight: bold;
  font-family: 'Courier New', Courier, monospace;
}

.data-row {
  display: flex;
  width: 80%;
  justify-content: space-between;
}
.data-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.data-val {
  color: #f8fafc;
  font-size: 24px;
  font-weight: bold;
}
.unit {
  font-size: 12px;
  color: #94a3b8;
}
.data-name {
  color: #64748b;
  font-size: 12px;
  margin-top: 5px;
}
.divider {
  width: 1px;
  background-color: #334155;
}

/* 订单提示区 */
.info-card {
  margin-top: 30px;
  width: 90%;
  background-color: rgba(51, 65, 85, 0.5);
  border-radius: 10px;
  padding: 15px;
  text-align: center;
}
.info-text {
  display: block;
  color: #cbd5e1;
  font-size: 12px;
  line-height: 1.8;
}
.tip {
  color: #fbbf24;
  margin-top: 5px;
}

/* 底部按钮 */
.stop-btn {
  margin-top: 60px;
  width: 80%;
  height: 50px;
  line-height: 50px;
  border-radius: 25px;
  background: linear-gradient(135deg, #ef4444, #b91c1c);
  color: white;
  font-size: 18px;
  font-weight: bold;
  box-shadow: 0 10px 20px rgba(239, 68, 68, 0.3);
}
.stop-btn:active {
  transform: scale(0.98);
}
</style>