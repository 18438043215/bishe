<template>
  <view class="container">
    <view class="header">
      <text class="title">我的充电账单</text>
    </view>
    
    <scroll-view scroll-y class="list-container">
      <view v-if="orderList.length === 0" class="empty-tip">
        <text>暂无充电记录</text>
      </view>
      
      <view class="order-card" v-for="(item, index) in orderList" :key="index">
        <view class="card-header">
          <text class="pile-name">桩号: {{ item.pileName || item.pileId || '未知终端' }}</text>
          <text :class="['status', item.status === 2 ? 'status-done' : 'status-charging']">
            {{ item.status === 2 ? '已完成' : '⚡ 充电中' }}
          </text>
        </view>
        
        <view class="card-body">
          <view class="info-row"><text class="label">订单编号:</text><text class="value">{{ item.orderNo }}</text></view>
          <view class="info-row"><text class="label">开始时间:</text><text class="value">{{ formatDate(item.startTime) }}</text></view>
          <view class="info-row" v-if="item.status === 2 && item.endTime"><text class="label">结束时间:</text><text class="value">{{ formatDate(item.endTime) }}</text></view>
        </view>
        
        <view class="card-footer">
          <view class="fee-box">
            <text class="fee-label">消费金额</text>
            <text class="fee-value">¥ {{ item.totalFee || '0.00' }}</text>
          </view>
          
          <button v-if="item.status !== 2" size="mini" type="warn" class="resume-btn" @click="goToCharging(item.orderNo)">
            查看并结算
          </button>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'

const orderList = ref([])

onShow(() => {
  fetchMyOrders()
})

const fetchMyOrders = () => {
  const token = uni.getStorageSync('token')
  if(!token) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    return
  }
  
  uni.showLoading({ title: '账单获取中...' })
  uni.request({
    url: 'http://localhost:8080/orders/my',
    method: 'GET',
    header: { 'Authorization': token },
    success: (res) => {
      uni.hideLoading()
      // 兼容多种状态码
      if ([200, 1, 0].includes(res.data.code)) {
        // 🚀 倒序排列：让最新订单出现在列表顶端
        orderList.value = (res.data.data || []).reverse()
      } else {
        uni.showToast({ title: res.data.msg || '获取失败', icon: 'none' })
      }
    },
    fail: () => {
      uni.hideLoading()
      uni.showToast({ title: '网络连接异常', icon: 'none' })
    }
  })
}

// 杀回实况大厅
const goToCharging = (orderNo) => {
  uni.navigateTo({
    url: `/pages/charging/charging?orderNo=${orderNo}`
  })
}

const formatDate = (dateString) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  if (isNaN(date.getTime())) return dateString // 防止日期格式异常
  return `${date.getFullYear()}-${String(date.getMonth()+1).padStart(2,'0')}-${String(date.getDate()).padStart(2,'0')} ${String(date.getHours()).padStart(2,'0')}:${String(date.getMinutes()).padStart(2,'0')}`
}
</script>

<style>
.container { min-height: 100vh; background-color: #f4f6f8; padding: 20px 15px; }
.header { margin-bottom: 20px; padding-top: 20px; }
.title { font-size: 22px; font-weight: bold; color: #1e293b; }
.empty-tip { text-align: center; color: #94a3b8; margin-top: 100px; font-size: 16px; }
.order-card { background: #fff; border-radius: 12px; padding: 16px; margin-bottom: 15px; box-shadow: 0 4px 12px rgba(0,0,0,0.06); }
.card-header { display: flex; justify-content: space-between; border-bottom: 1px solid #f1f5f9; padding-bottom: 10px; margin-bottom: 10px; }
.pile-name { font-weight: bold; font-size: 15px; color: #334155; }
.status { font-size: 13px; font-weight: bold; }
.status-done { color: #07c160; }
.status-charging { color: #f59e0b; }
.card-body { margin-bottom: 10px; }
.info-row { display: flex; justify-content: space-between; margin-bottom: 6px; font-size: 13px; }
.label { color: #64748b; }
.value { color: #334155; font-family: monospace; }
.card-footer { display: flex; justify-content: space-between; align-items: center; border-top: 1px dashed #e2e8f0; padding-top: 12px; }
.fee-box { display: flex; align-items: baseline; }
.fee-label { font-size: 13px; color: #475569; margin-right: 8px; }
.fee-value { font-size: 18px; color: #e11d48; font-weight: bold; }
.resume-btn { margin: 0; border-radius: 20px; font-size: 12px; }
</style>