<template>
  <div class="dashboard-container">
    <div class="header-title">
      <h2>🌐 充电网络全局数据监控中心</h2>
    </div>

    <el-row :gutter="20" class="mb-4">
      <el-col :span="6">
        <el-card shadow="hover" class="data-card bg-blue">
          <div class="card-header"><el-icon><Money /></el-icon> 累计总营收</div>
          <div class="card-body">
            <span class="symbol">￥</span>
            <span class="number">{{ dashboardData.totalRevenue.toFixed(2) }}</span>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="data-card bg-green">
          <div class="card-header"><el-icon><Document /></el-icon> 今日活跃订单</div>
          <div class="card-body">
            <span class="number">{{ dashboardData.todayOrders }}</span>
            <span class="unit">笔</span>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="data-card bg-orange">
          <div class="card-header"><el-icon><User /></el-icon> 平台注册车主</div>
          <div class="card-body">
            <span class="number">{{ dashboardData.newUsers }}</span>
            <span class="unit">人</span>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="data-card bg-red">
          <div class="card-header"><el-icon><Lightning /></el-icon> 入网充电终端</div>
          <div class="card-body">
            <span class="number">{{ dashboardData.totalPiles }}</span>
            <span class="unit">台</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mb-4">
      <el-col :span="16">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-title">📈 近七日营收趋势分析</div>
          </template>
          <div ref="lineChartRef" style="width: 100%; height: 280px;"></div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-title">⚙️ 全网电桩实时运行状态</div>
          </template>
          <div ref="pieChartRef" style="width: 100%; height: 280px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row>
      <el-col :span="24">
        <el-card shadow="hover" class="table-card">
          <template #header>
            <div class="card-title">⚡ 最新充电动态追溯</div>
          </template>
          <el-table :data="recentOrders" stripe style="width: 100%">
            <el-table-column prop="orderNo" label="业务单号" width="200" show-overflow-tooltip />
            <el-table-column prop="user" label="车主" width="120" />
            <el-table-column prop="pile" label="充电终端" />
            <el-table-column prop="startTime" label="接入时间" width="180" />
            <el-table-column prop="status" label="当前状态" width="150">
              <template #default="scope">
                <el-tag :type="scope.row.status === '充电中' ? 'success' : 'info'" effect="dark">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="综合操作" width="120" fixed="right">
              <template #default="scope">
                <el-button link type="primary" size="small" @click="handleViewDetails(scope.row)">
                  查看明细
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="detailsVisible" title="🔍 充电订单档案" width="650px" center>
      <el-descriptions :column="2" border class="detail-desc">
        <el-descriptions-item label="📝 业务单号" :span="2">{{ currentOrderDetails.orderNo }}</el-descriptions-item>
        
        <el-descriptions-item label="👤 车主标识">{{ currentOrderDetails.user }}</el-descriptions-item>
        <el-descriptions-item label="🔋 充电终端">{{ currentOrderDetails.pile }}</el-descriptions-item>
        
        <el-descriptions-item label="⏱️ 接入时间">{{ currentOrderDetails.startTime }}</el-descriptions-item>
        <el-descriptions-item label="🏁 结束时间">
          {{ currentOrderDetails.status === '充电中' ? '正在充电中...' : currentOrderDetails.endTime }}
        </el-descriptions-item>
        
        <el-descriptions-item label="⚡ 充入电量">
          <span style="color: #E6A23C; font-weight: bold; font-size: 16px;">
            {{ currentOrderDetails.power }} kW·h
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="💰 消费金额">
          <span style="color: #F56C6C; font-weight: bold; font-size: 16px;">
            ￥{{ currentOrderDetails.cost }}
          </span>
        </el-descriptions-item>
        
        <el-descriptions-item label="⚙️ 实时状态" :span="2">
          <el-tag :type="currentOrderDetails.status === '充电中' ? 'success' : 'info'" effect="dark">
            {{ currentOrderDetails.status }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" @click="detailsVisible = false" style="width: 100%;">确认阅毕</el-button>
        </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { Money, Document, User, Lightning } from '@element-plus/icons-vue'

const dashboardData = reactive({
  totalRevenue: 0.0,
  todayOrders: 0,
  newUsers: 0,
  totalPiles: 0
})

const recentOrders = ref([])
let timer = null 

const detailsVisible = ref(false)
const currentOrderDetails = ref({})

const handleViewDetails = (row) => {
  currentOrderDetails.value = row 
  detailsVisible.value = true     
}

const fetchDashboardData = async (isSilent = false) => {
  try {
    const token = localStorage.getItem('token')
    if (!token) return

    if (isSilent) {
      console.log("💓 心跳触发：正在拉取最新大屏数据...", new Date().toLocaleTimeString())
    }

    const res = await axios.get(`http://localhost:8080/admin/dashboard?t=${new Date().getTime()}`, {
      headers: { 'Authorization': token }
    })
    
    if (res.data.code === 200 || res.data.code == '200' || res.data.code === 1) {
      const data = res.data.data
      
      dashboardData.totalRevenue = data.totalRevenue ?? 0.0
      dashboardData.todayOrders = data.todayOrders ?? 0
      dashboardData.newUsers = data.newUsers ?? 0
      dashboardData.totalPiles = data.totalPiles ?? 0
      
      updatePieChart(data.idleCount, data.chargingCount, data.repairCount)

      if (data.chartData && data.chartData.length > 0) {
        updateLineChart(data.chartData)
      }

      if (!isSilent) ElMessage.success('基站数据同步完毕，心跳监控已开启！')
    }
  } catch (err) {
    if (!isSilent) {
      ElMessage.error('获取真实数据失败，请检查后端引擎是否点火')
    }
  }
}

// 🚀 核心升级：完整生命周期订单数据抓取
const fetchRecentOrders = async () => {
  try {
    const token = localStorage.getItem('token')
    if (!token) return

    const res = await axios.get(`http://localhost:8080/admin/dashboard/orders`, {
      headers: { 'Authorization': token }
    })
    
    if (res.data.code === 200 || res.data.code == '200' || res.data.code === 1) {
      recentOrders.value = res.data.data.map(order => {
        const statusStr = order.status === 2 ? '已完成' : '充电中'
        
        // 1. 解析开始时间
        let timeStr = order.startTime || order.start_time || '-'
        if (Array.isArray(timeStr)) {
          timeStr = `${timeStr[0]}-${String(timeStr[1]).padStart(2,'0')}-${String(timeStr[2]).padStart(2,'0')} ${String(timeStr[3]).padStart(2,'0')}:${String(timeStr[4]||0).padStart(2,'0')}`
        } else if (timeStr !== '-') {
          const d = new Date(timeStr)
          timeStr = `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')} ${String(d.getHours()).padStart(2,'0')}:${String(d.getMinutes()).padStart(2,'0')}`
        }

        // 2. 🚀 解析结束时间
        let eTimeStr = order.endTime || order.end_time || '-'
        if (Array.isArray(eTimeStr)) {
          eTimeStr = `${eTimeStr[0]}-${String(eTimeStr[1]).padStart(2,'0')}-${String(eTimeStr[2]).padStart(2,'0')} ${String(eTimeStr[3]).padStart(2,'0')}:${String(eTimeStr[4]||0).padStart(2,'0')}`
        } else if (eTimeStr !== '-') {
          const d = new Date(eTimeStr)
          eTimeStr = `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')} ${String(d.getHours()).padStart(2,'0')}:${String(d.getMinutes()).padStart(2,'0')}`
        }

        return {
          orderNo: order.orderNo || order.order_no || '暂无流水号',
          user: '用户 ID: ' + (order.userId || order.user_id || '匿名'),
          pile: '编号: ' + (order.pileCode || order.pile_code || order.pileId || order.pile_id || '未知'),
          startTime: timeStr,
          endTime: eTimeStr,
          // 🚀 兜底解析金额与电量，防备后端没传这俩字段导致前端报错
          cost: Number(order.totalMoney || order.total_money || order.cost || 0).toFixed(2),
          power: Number(order.power || order.kwh || order.degree || 0).toFixed(2),
          status: statusStr
        }
      })
    }
  } catch (err) {
    console.error('动态数据流拉取失败', err)
  }
}

// --- ECharts 图表区 ---
const lineChartRef = ref(null) 
const pieChartRef = ref(null) 

const initCharts = () => {
  if (!lineChartRef.value || !pieChartRef.value) return 
  
  const lineChart = echarts.init(lineChartRef.value)
  lineChart.setOption({
    tooltip: { trigger: 'axis' }, 
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { 
      type: 'category', 
      boundaryGap: false,
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: { type: 'value', name: '营收 (元)' },
    series: [
      {
        name: '平台总营收',
        type: 'line',
        smooth: true, 
        color: '#409EFF',
        areaStyle: { 
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64,158,255,0.5)' },
            { offset: 1, color: 'rgba(64,158,255,0.0)' }
          ])
        },
        data: [0, 0, 0, 0, 0, 0, 0] 
      }
    ]
  })

  const pieChart = echarts.init(pieChartRef.value)
  pieChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: '0%', left: 'center' },
    series: [
      {
        name: '设备状态',
        type: 'pie',
        radius: ['45%', '75%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
        label: { show: false, position: 'center' },
        emphasis: { label: { show: true, fontSize: '18', fontWeight: 'bold' } },
        labelLine: { show: false },
        data: [
          { value: 0, name: '充电中', itemStyle: { color: '#67C23A' } },
          { value: 0, name: '空闲待机', itemStyle: { color: '#E6A23C' } },
          { value: 0, name: '异常维保', itemStyle: { color: '#F56C6C' } }
        ]
      }
    ]
  })
  
  window.addEventListener('resize', () => {
    lineChart.resize()
    pieChart.resize()
  })
}

const updateLineChart = (chartData) => {
  if (!lineChartRef.value) return;
  const myChart = echarts.getInstanceByDom(lineChartRef.value);
  if (!myChart) return; 

  const dates = chartData.map(item => item.clickDate || item.date || item.DATE || '')
  const values = chartData.map(item => item.totalMoney || item.revenue || item.REVENUE || 0)

  myChart.setOption({
    xAxis: { data: dates },
    series: [{ data: values }]
  }, false);
}

const updatePieChart = (idle, charging, repair) => {
  if (!pieChartRef.value) return;
  const myChart = echarts.getInstanceByDom(pieChartRef.value);
  if (!myChart) return;

  myChart.setOption({
    series: [{
      data: [
        { value: charging || 0, name: '充电中', itemStyle: { color: '#67C23A' } },
        { value: idle || 0, name: '空闲待机', itemStyle: { color: '#E6A23C' } },
        { value: repair || 0, name: '异常维保', itemStyle: { color: '#F56C6C' } }
      ]
    }]
  });
}

onMounted(() => {
  console.log("🟢 监控中心雷达开启！");
  
  setTimeout(() => {
    initCharts()
    fetchDashboardData(false) 
    fetchRecentOrders() 
  }, 100)

  timer = setInterval(() => {
    fetchDashboardData(true)
    fetchRecentOrders() 
  }, 5000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
})
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
  background-color: #f0f2f5; 
  min-height: calc(100vh - 60px);
}
.header-title {
  margin-bottom: 20px;
}
.header-title h2 {
  margin: 0;
  color: #303133;
}
.mb-4 { margin-bottom: 20px; }
.data-card { border-radius: 10px; color: white; border: none; transition: all 0.3s; }
.data-card:hover { transform: translateY(-5px); box-shadow: 0 8px 15px rgba(0,0,0,0.1); }
.card-header { font-size: 16px; margin-bottom: 15px; opacity: 0.9; display: flex; align-items: center; gap: 8px;}
.card-body { text-align: right; }
.number { font-size: 32px; font-weight: bold; }
.symbol { font-size: 18px; margin-right: 5px; }
.unit { font-size: 14px; margin-left: 5px; opacity: 0.8;}

.bg-blue { background: linear-gradient(135deg, #409EFF, #66b1ff); }
.bg-green { background: linear-gradient(135deg, #67C23A, #85ce61); }
.bg-orange { background: linear-gradient(135deg, #E6A23C, #ebb563); }
.bg-red { background: linear-gradient(135deg, #F56C6C, #f78989); }

.chart-card { border-radius: 10px; height: 360px; }
.table-card { border-radius: 10px; min-height: 300px; }
.card-title { font-weight: bold; font-size: 16px; color: #333; }

/* 🚀 工业级明细列表样式 */
.detail-desc {
  margin-top: 10px;
}
:deep(.el-descriptions__label) {
  width: 100px; /* 锁死标签宽度，排列更整齐 */
  font-weight: bold;
  background-color: #f8f9fa !important;
  color: #606266;
}
:deep(.el-descriptions__content) {
  font-family: monospace; /* 订单号数字用等宽字体更专业 */
  font-size: 14px;
}
</style>