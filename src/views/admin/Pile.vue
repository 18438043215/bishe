<template>
  <div class="pile-container">
    <el-card shadow="never" class="box-card">
      <div class="header-action">
        <div class="search-box">
          <el-input v-model="searchQuery" placeholder="请输入物理编号搜索" clearable prefix-icon="Search" style="width: 250px; margin-right: 10px;" @keyup.enter="handleSearch" />
          <el-button type="primary" @click="handleSearch">搜索雷达</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </div>
        <el-button type="success" icon="Plus" @click="handleAdd">部署新电桩</el-button>
      </div>

      <el-table :data="tableData" stripe border style="width: 100%; margin-top: 20px;" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="pileCode" label="物理编号" width="150" align="center">
          <template #default="scope">
            <strong>{{ scope.row.pileCode }}</strong>
          </template>
        </el-table-column>
        <el-table-column prop="stationId" label="所属电站ID" align="center" />
        <el-table-column prop="currentPrice" label="当前电价 (元/度)" width="150" align="center">
          <template #default="scope">
            <span style="color: #f56c6c; font-weight: bold;">￥{{ scope.row.currentPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="设备状态" width="120" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 0" type="success" effect="dark">🟢 空闲待机</el-tag>
            <el-tag v-else-if="scope.row.status === 1" type="warning" effect="dark">⚡ 充电运转中</el-tag>
            <el-tag v-else type="danger" effect="dark">🔧 故障/维保</el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="综合调度指挥" width="300" align="center" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" link @click="handleEdit(scope.row)">调价/编辑</el-button>
            <el-button size="small" type="danger" link @click="handleDelete(scope.row)">拆除设备</el-button>
            
            <el-divider direction="vertical" />

            <el-button 
              v-if="scope.row.status === 0" 
              type="danger" size="small" plain
              @click="handleStatusChange(scope.row, 2)">
              一键停机维保
            </el-button>
            
            <el-button 
              v-if="scope.row.status === 2" 
              type="success" size="small" plain
              @click="handleStatusChange(scope.row, 0)">
              检修完毕，通电上线
            </el-button>

            <span v-if="scope.row.status === 1" style="color: #909399; font-size: 12px; margin-left: 10px;">
              🚫 运转中，锁定维保
            </span>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-box">
        <el-pagination background layout="prev, pager, next, total" :total="tableData.length" style="margin-top: 20px; justify-content: flex-end;" />
      </div>
    </el-card>

    <el-dialog :title="dialogType === 'add' ? '部署新充电桩' : '调整充电桩参数'" v-model="dialogVisible" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="所属电站ID">
          <el-input v-model="form.stationId" placeholder="请输入数字，例如：1" :disabled="dialogType === 'edit'" />
        </el-form-item>
        <el-form-item label="电价(元/度)">
          <el-input v-model="form.currentPrice" placeholder="例如：1.50" />
        </el-form-item>
        <el-form-item label="当前状态">
          <el-select v-model="form.status" placeholder="系统自动分配" style="width: 100%;" disabled>
            <el-option label="空闲中" :value="0" />
            <el-option label="充电中" :value="1" />
            <el-option label="维护中" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">下达指令</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const BASE_URL = 'http://localhost:8080'
const searchQuery = ref('')
const allPiles = ref([]) // 🚀 基地全量台账缓存，防击穿后端
const tableData = ref([]) 
const loading = ref(false)

const loadPiles = async () => {
  loading.value = true
  try {
    const token = localStorage.getItem('token')
    const res = await axios.get(`${BASE_URL}/piles/list`, {
      headers: { 'Authorization': token }
    })
    
    if (res.data.code === 200 || res.data.code == '200' || res.data.code === 1) {
      allPiles.value = res.data.data // 将全量数据锁入本地保险箱
      handleSearch() // 🚀 获取数据后，自动根据当前搜索框内容过滤一次表格
    } else {
      ElMessage.warning('拉取台账异常：' + res.data.msg)
    }
  } catch (err) {
    ElMessage.error('无法连接调度基站')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadPiles()
})

// 🔍 核心：真实雷达扫描过滤 (基于本地内存，极速响应)
const handleSearch = () => {
  if (!searchQuery.value) {
    // 搜索框为空，直接展示全量数据
    tableData.value = [...allPiles.value]
  } else {
    // 忽略大小写进行模糊匹配
    const keyword = searchQuery.value.trim().toLowerCase()
    tableData.value = allPiles.value.filter(pile => 
      pile.pileCode && pile.pileCode.toLowerCase().includes(keyword)
    )
    if (tableData.value.length === 0) {
      ElMessage.warning(`未扫描到编号包含 "${searchQuery.value}" 的设备`)
    }
  }
}

// ♻️ 重置雷达
const resetSearch = () => {
  searchQuery.value = ''
  tableData.value = [...allPiles.value]
  ElMessage.info('雷达已重置，显示全网设备')
}

// --- 弹窗与表单控制 ---
const dialogVisible = ref(false)
const dialogType = ref('add') 
const form = reactive({ id: '', pileCode: '', stationId: '', currentPrice: '', status: 0 })

const handleAdd = () => {
  dialogType.value = 'add'
  Object.assign(form, { id: '', pileCode: '', stationId: '', currentPrice: '', status: 0 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogType.value = 'edit'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

// 💥 拆除设备 (Delete)
const handleDelete = (row) => {
  if (row.status === 1) {
    return ElMessage.warning('设备运转中，禁止拆除！')
  }

  ElMessageBox.confirm(`确定要从物理网段拆除该充电桩吗？（编号: ${row.pileCode}）`, '危险指令', {
    confirmButtonText: '强制拆除',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(async () => {
    try {
      const token = localStorage.getItem('token') 
      const res = await axios.delete(`${BASE_URL}/piles/${row.id}`, {
        headers: { 'Authorization': token } 
      })
      
      if(res.data.code === 200 || res.data.code == '200' || res.data.code === 1){
         ElMessage.success('💣 充电桩已被成功抹除！')
         loadPiles() 
      } else {
         ElMessage.error(res.data.msg || '拆除失败')
      }
    } catch(e) {
      ElMessage.error('网络或权限错误，执行失败')
    }
  }).catch(() => {})
}

// 🚀 新增 / 编辑 (Create & Update)
const submitForm = async () => {
  try {
    const token = localStorage.getItem('token')
    const headers = { 'Authorization': token }
    
    if (dialogType.value === 'add') {
      const res = await axios.post(`${BASE_URL}/piles/add`, null, {
        params: { 
          stationId: form.stationId,
          basePrice: form.currentPrice
        },
        headers: headers
      })
      if (res.data.code === 200 || res.data.code == '200' || res.data.code === 1) {
        ElMessage.success('✨ 新设备部署成功！')
      } else { return ElMessage.error(res.data.msg) }
    } else {
      const res = await axios.put(`${BASE_URL}/piles/${form.id}/price`, null, {
        params: { newPrice: form.currentPrice },
        headers: headers
      })
      if (res.data.code === 200 || res.data.code == '200' || res.data.code === 1) {
        ElMessage.success('🛠️ 设备参数调整成功！')
      } else { return ElMessage.error(res.data.msg) }
    }

    dialogVisible.value = false
    loadPiles() 

  } catch (err) {
    ElMessage.error('指令下达失败')
  }
}

// 🔧 核心：工业级状态调度 (TPM)
const handleStatusChange = (row, targetStatus) => {
  const actionText = targetStatus === 2 ? '强制断网维保' : '恢复通电上线'
  
  ElMessageBox.confirm(`确定对设备 [${row.pileCode}] 下达【${actionText}】指令吗？`, `TPM 调度控制`, {
    confirmButtonText: '确认执行',
    cancelButtonText: '取消',
    type: targetStatus === 2 ? 'warning' : 'success',
  }).then(async () => {
    try {
      const token = localStorage.getItem('token')
      const res = await axios.put(`${BASE_URL}/piles/${row.id}/status`, null, {
        params: { status: targetStatus },
        headers: { 'Authorization': token }
      })

      if (res.data.code === 200 || res.data.code == '200' || res.data.code === 1) {
        ElMessage.success(`设备 [${row.pileCode}] 调度成功！`)
        loadPiles()
      } else {
        ElMessage.error(res.data.msg || '调度遭遇阻碍')
      }
    } catch (err) {
      ElMessage.error('无法连接底层物理设备')
    }
  }).catch(() => {})
}
</script>

<style scoped>
.pile-container { padding: 20px; }
.header-action { display: flex; justify-content: space-between; align-items: center; }
.search-box { display: flex; align-items: center; }
.pagination-box { display: flex; margin-top: 20px; }
</style>