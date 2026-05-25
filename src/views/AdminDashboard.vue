<template>
  <div class="dashboard-container">
    <el-card class="data-card">
      <template #header>
        <div class="header-title">📊 新能源充电桩后台 - 数字化监控大屏</div>
      </template>
      
      <el-row :gutter="20" class="stats-row">
        <el-col :span="8">
          <div class="stat-item">
            <p class="label">累计总营收</p>
            <h2 class="amount-small">￥ {{ totalMoney }}</h2>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="stat-item">
            <p class="label">今日订单量</p>
            <h2 class="amount-small" style="color: #409EFF">{{ todayOrders }} 单</h2>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="stat-item">
            <p class="label">管理电桩数</p>
            <h2 class="amount-small" style="color: #67C23A">{{ totalPiles }} 台</h2>
          </div>
        </el-col>
      </el-row>

      <el-divider>营收走势分析</el-divider>

      <div id="revenue-chart" style="width: 100%; height: 350px; margin-bottom: 20px;"></div>

      <el-button type="primary" size="large" @click="manualRefresh" :loading="loading" round>
        立即刷新实时数据
      </el-button>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import axios from 'axios'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'

const totalMoney = ref(0.00)
const totalPiles = ref(0)
const todayOrders = ref(0)
const loading = ref(false)
let timer = null

// 手动刷新按钮触发的逻辑
const manualRefresh = async () => {
  loading.value = true;
  await fetchData();
  loading.value = false;
  ElMessage.success('数据已更新');
}

// 核心：获取数据并渲染 (支持静默刷新，防缓存)
const fetchData = async () => {
  try {
    const token = localStorage.getItem('token'); 
    if (!token) {
      console.warn("未检测到登录 Token，心跳中断");
      return;
    }

    console.log("💓 心跳触发：正在拉取最新大屏数据...", new Date().toLocaleTimeString());

    // 在 URL 后面加上时间戳 `?t=...`，彻底粉碎浏览器缓存！
    const res = await axios.get(`http://localhost:8080/admin/dashboard?t=${new Date().getTime()}`, {
      headers: { 'Authorization': token }
    })
    
    if (res.data.code === 200 || res.data.code === 1) {
      const vo = res.data.data
      totalMoney.value = vo.totalRevenue
      totalPiles.value = vo.totalPiles
      todayOrders.value = vo.todayOrders

      if (vo.chartData && vo.chartData.length > 0) {
        renderChart(vo.chartData)
      }
    }
  } catch (error) {
    console.error("后台数据心跳同步失败", error)
  }
}

// ECharts 平滑渲染函数
const renderChart = (chartData) => {
  const chartDom = document.getElementById('revenue-chart')
  if (!chartDom) return;

  // 复用已有的 ECharts 实例，防止每 5 秒重画一次导致闪烁
  let myChart = echarts.getInstanceByDom(chartDom)
  if (!myChart) {
    myChart = echarts.init(chartDom)
  }
  
  const dates = chartData.map(item => item.clickDate)
  const values = chartData.map(item => item.totalMoney)

  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates
    },
    yAxis: { type: 'value', name: '金额 (元)' },
    series: [
      {
        name: '日营收',
        type: 'line',
        smooth: true,
        data: values,
        areaStyle: { color: 'rgba(64, 158, 255, 0.2)' },
        itemStyle: { color: '#409EFF' },
        lineStyle: { width: 3 }
      }
    ]
  }
  myChart.setOption(option, false) 
}

// 🚀 战术点火：页面挂载时启动
onMounted(() => {
  console.log("🟢 大屏组件已挂载，引擎启动！");
  fetchData() // 首屏加载
  
  // 开启 5 秒心跳轮询
  timer = setInterval(() => {
    fetchData()
  }, 5000)
})

// 战术撤退：离开大屏时必须销毁定时器
onUnmounted(() => {
  if (timer) {
    console.log("🔴 离开大屏，引擎关闭！");
    clearInterval(timer)
    timer = null
  }
})
</script>

<style scoped>
.dashboard-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #1a1a2e;
  padding: 20px;
}
.data-card {
  width: 800px;
  text-align: center;
  border-radius: 20px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.5);
}
.header-title {
  font-weight: bold;
  font-size: 22px;
  color: #409EFF;
}
.stats-row {
  margin: 20px 0;
}
.stat-item {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 12px;
  transition: all 0.3s; 
}
.stat-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}
.label {
  color: #909399;
  font-size: 14px;
  margin-bottom: 5px;
}
.amount-small {
  color: #f56c6c;
  font-size: 24px;
  margin: 0;
}
</style>