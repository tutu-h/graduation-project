<template>
  <div class="realtime-overview">
    <!-- 顶部导航栏 -->
    <div class="overview-header">
      <div class="header-left">
        <h2>实时监测概览</h2>
      </div>
      <div class="header-stats">
        <div class="stat-item">
          <span class="stat-label">煤矿总数</span>
          <span class="stat-value">{{ coalMines.length }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">正常</span>
          <span class="stat-value text-green-500">{{ normalCount }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">预警中</span>
          <span class="stat-value text-orange-500">{{ warningCount }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">危险</span>
          <span class="stat-value text-red-500">{{ dangerCount }}</span>
        </div>
      </div>
      <div class="header-actions">
        <!-- 警告信息按钮 -->
        <el-badge :value="warningMessages.length" :hidden="warningMessages.length === 0" :max="99">
          <el-button type="warning" @click="showWarningPanel = true">
            <el-icon><Bell /></el-icon>
            警告信息
          </el-button>
        </el-badge>
      </div>
    </div>

    <!-- 加载中状态 -->
    <div v-if="loading" class="loading-state">
      <el-skeleton :rows="3" animated />
      <el-skeleton :rows="3" animated />
      <el-skeleton :rows="3" animated />
    </div>

    <!-- 煤矿卡片列表 -->
    <div v-else class="coal-mine-grid">
      <div
        v-for="mine in coalMines"
        :key="mine.id"
        class="coal-mine-card"
        :class="[getRiskClass(mine.riskLevel), { 'updating': mine.lastUpdateTime && Date.now() - mine.lastUpdateTime < 1000 }]"
        @click="goToDetail(mine.id)"
      >
        <div class="card-header">
          <el-icon :size="32" :color="getRiskColor(mine.riskLevel)">
            <OfficeBuilding />
          </el-icon>
          <div class="mine-info">
            <h3>{{ mine.name }}</h3>
            <p class="mine-location">{{ mine.location }}</p>
          </div>
          <el-tag :type="getRiskTagType(mine.riskLevel)" size="large">
            {{ getRiskLabel(mine.riskLevel) }}
          </el-tag>
        </div>

        <div class="card-content">
          <div class="risk-meter">
            <div 
              class="risk-bar" 
              :style="{ width: (mine.riskLevel || 0) + '%', background: getRiskColor(mine.riskLevel) }"
            ></div>
          </div>
          <div class="risk-value">
            <span v-if="mine.riskLevel > 0">风险指数: {{ mine.riskLevel }}</span>
            <span v-else class="loading-text">数据加载中...</span>
          </div>
        </div>

        <div class="card-footer">
          <div class="key-data">
            <div class="data-item">
              <span class="label">瓦斯</span>
              <span class="value" :class="{ 'loading': !mine.hasData }">
                {{ mine.hasData ? mine.gasConcentration?.toFixed(2) + '%' : '--' }}
              </span>
            </div>
            <div class="data-item">
              <span class="label">温度</span>
              <span class="value" :class="{ 'loading': !mine.hasData }">
                {{ mine.hasData ? mine.temperature?.toFixed(1) + '°C' : '--' }}
              </span>
            </div>
            <div class="data-item">
              <span class="label">通风</span>
              <span class="value" :class="{ 'loading': !mine.hasData }">
                {{ mine.hasData ? mine.ventilationRate?.toFixed(1) : '--' }}
              </span>
            </div>
          </div>
          <div class="view-detail">
            <el-button type="primary" size="small">
              查看详情 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="!loading && coalMines.length === 0" class="empty-state">
      <el-icon :size="64" color="#ccc"><OfficeBuilding /></el-icon>
      <p>暂无煤矿信息</p>
    </div>

    <!-- 警告信息抽屉 -->
    <el-drawer
      v-model="showWarningPanel"
      title="警告信息记录"
      direction="rtl"
      size="400px"
    >
      <div class="warning-panel">
        <div class="warning-panel-header warning-header">
          <span>共 {{ warningMessages.length }} 条警告记录</span>
          <el-button size="small" type="warning" plain @click="clearWarningMessages">清空全部</el-button>
        </div>
        
        <el-scrollbar height="calc(100vh - 180px)">
          <div v-if="warningMessages.length === 0" class="no-warnings">
            <el-icon :size="48" color="#f97316"><Bell /></el-icon>
            <p>暂无警告信息</p>
          </div>
          
          <div
            v-for="(msg, index) in warningMessages"
            :key="index"
            class="warning-item warning"
            @click="goToDetail(msg.coalMineId)"
          >
            <div class="warning-item-header">
              <el-tag type="warning" size="small">警告</el-tag>
              <span class="warning-time">{{ formatTime(msg.timestamp) }}</span>
            </div>
            <div class="warning-coalmine">{{ msg.coalMineName }}</div>
            <div class="warning-message">{{ msg.message }}</div>
            <div class="warning-detail">
              <span>异常指数: {{ (msg.anomalyScore * 100).toFixed(1) }}%</span>
              <span>风险等级: {{ msg.riskLevel }}级</span>
            </div>
            <div class="click-hint">点击查看详情 →</div>
          </div>
        </el-scrollbar>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, onActivated, onDeactivated, inject } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { OfficeBuilding, ArrowRight, Bell } from '@element-plus/icons-vue'
import request from '../utils/request'

// 组件名称，用于 KeepAlive 缓存
defineOptions({
  name: 'RealtimeOverview'
})

const router = useRouter()

// 报警消息接口
interface WarningMessage {
  coalMineId: number
  coalMineName: string
  level: 'danger' | 'warning'
  message: string
  anomalyScore: number
  riskLevel: number
  timestamp: Date
}

// 注入全局的危险预警函数（来自 Layout.vue）
const addDangerMessage = inject('addDangerMessage') as (warning: Omit<WarningMessage, 'timestamp'>) => void

// 警告信息列表（本地保留）
const warningMessages = ref<WarningMessage[]>([])
const showWarningPanel = ref(false)

// 加载状态
const loading = ref(false)
// 是否已经初始化过
const isInitialized = ref(false)

// 煤矿风险数据接口
interface CoalMineRisk {
  id: number
  name: string
  location: string
  riskLevel: number
  gasConcentration?: number
  temperature?: number
  ventilationRate?: number
  coConcentration?: number
  oxygenConcentration?: number
  fanStatus?: number
  hasData?: boolean
  lastUpdateTime?: number
}

const coalMines = ref<CoalMineRisk[]>([])
let ws: WebSocket | null = null

// 统计数据
const normalCount = computed(() => coalMines.value.filter(m => m.riskLevel <= 30).length)
const warningCount = computed(() => coalMines.value.filter(m => m.riskLevel > 30 && m.riskLevel <= 70).length)
const dangerCount = computed(() => coalMines.value.filter(m => m.riskLevel > 70).length)

// 风险等级样式
const getRiskClass = (level: number) => {
  if (level > 70) return 'danger'
  if (level > 30) return 'warning'
  return 'normal'
}

const getRiskColor = (level: number) => {
  if (level > 70) return '#dc2626'
  if (level > 30) return '#f97316'
  return '#22c55e'
}

const getRiskTagType = (level: number) => {
  if (level > 70) return 'danger'
  if (level > 30) return 'warning'
  return 'success'
}

const getRiskLabel = (level: number) => {
  if (level > 70) return '危险'
  if (level > 30) return '预警'
  return '正常'
}

// 格式化时间
const formatTime = (date: Date | string) => {
  const d = typeof date === 'string' ? new Date(date) : date
  if (isNaN(d.getTime())) {
    return String(date)
  }
  return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
}

// 清空警告信息
const clearWarningMessages = () => {
  warningMessages.value = []
  ElMessage.success('已清空全部警告信息')
}

// 添加警告信息（本地）
const addWarningMessage = (warning: Omit<WarningMessage, 'timestamp'>) => {
  warningMessages.value.unshift({
    ...warning,
    timestamp: new Date()
  })
  // 最多保留100条记录
  if (warningMessages.value.length > 100) {
    warningMessages.value = warningMessages.value.slice(0, 100)
  }
}

// 从缓存加载煤矿列表
const loadCoalMinesFromCache = () => {
  try {
    const cached = localStorage.getItem('coalMines')
    if (cached) {
      const mines = JSON.parse(cached)
      coalMines.value = mines.map((mine: any) => ({
        ...mine,
        riskLevel: 0,
        gasConcentration: 0,
        temperature: 0,
        ventilationRate: 0,
        hasData: false,
        lastUpdateTime: 0
      }))
      return true
    }
  } catch (e) {
    console.error('读取缓存失败:', e)
  }
  return false
}

// 保存煤矿列表到缓存
const saveCoalMinesToCache = (mines: any[]) => {
  try {
    localStorage.setItem('coalMines', JSON.stringify(mines))
  } catch (e) {
    console.error('保存缓存失败:', e)
  }
}

// 获取煤矿列表
const fetchCoalMines = async () => {
  if (isInitialized.value) {
    return
  }
  isInitialized.value = true
  
  const hasCache = loadCoalMinesFromCache()
  
  if (hasCache) {
    connectWebSocket()
  }
  
  try {
    const response = await request.get('/coal-mines')
    if (response.code === 200) {
      saveCoalMinesToCache(response.data)
      
      coalMines.value = response.data.map((mine: any) => ({
        ...mine,
        riskLevel: 0,
        gasConcentration: 0,
        temperature: 0,
        ventilationRate: 0,
        hasData: false,
        lastUpdateTime: 0
      }))
      
      if (!hasCache) {
        connectWebSocket()
      }
    }
  } catch (error) {
    console.error('获取煤矿列表失败:', error)
    if (!hasCache) {
      ElMessage.error('获取煤矿列表失败')
    }
  }
}

// WebSocket 连接
const connectWebSocket = () => {
  try {
    ws = new WebSocket('ws://localhost:8080/ws/monitoring/overview')

    ws.onopen = () => {
      console.log('WebSocket 连接成功')
      const coalMineIds = coalMines.value.map(m => m.id)
      ws?.send(JSON.stringify({ type: 'subscribe', coalMineIds }))
    }

    ws.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        const monitoringData = data.monitoringData || data
        const analysis = data.warningAnalysis || data.anomalyResult
        const coalMineId = monitoringData.coalMineId

        const mine = coalMines.value.find(m => m.id === coalMineId)
        if (mine && analysis) {
          mine.gasConcentration = monitoringData.gasConcentration
          mine.coConcentration = monitoringData.coConcentration
          mine.oxygenConcentration = monitoringData.oxygenConcentration
          mine.temperature = monitoringData.temperature
          mine.ventilationRate = monitoringData.ventilationRate
          mine.fanStatus = monitoringData.fanStatus
          mine.riskLevel = analysis.currentRiskLevel || 0
          mine.hasData = true
          mine.lastUpdateTime = Date.now()

          if (loading.value) {
            loading.value = false
          }

          // 检测预警
          const currentRiskLevel = analysis.currentRiskLevel || 0
          const riskLevel = analysis.riskLevel || 1
          const ruleAlerts = analysis.ruleAlerts || []
          const suggestions = analysis.suggestions || []

          const warningMessage = ruleAlerts[0] || suggestions[0] || `风险指数达到 ${currentRiskLevel}`

          if (currentRiskLevel >= 70 || riskLevel >= 4) {
            // 危险预警 - 使用全局函数（弹窗 + 按钮）
            if (addDangerMessage) {
              addDangerMessage({
                coalMineId: coalMineId,
                coalMineName: mine.name,
                level: 'danger',
                message: warningMessage,
                anomalyScore: analysis.anomalyScore || 0,
                riskLevel: riskLevel
              })
            }
          } else if (currentRiskLevel >= 50 || riskLevel >= 3) {
            // 警告信息 - 本地列表
            addWarningMessage({
              coalMineId: coalMineId,
              coalMineName: mine.name,
              level: 'warning',
              message: warningMessage,
              anomalyScore: analysis.anomalyScore || 0,
              riskLevel: riskLevel
            })
          }
        }
      } catch (e) {
        console.error('解析数据失败:', e)
      }
    }

    ws.onerror = (error) => {
      console.error('WebSocket连接错误:', error)
    }

    ws.onclose = () => {
      console.log('WebSocket 连接关闭')
    }
  } catch (e) {
    console.error('连接WebSocket失败:', e)
  }
}

// 跳转到详情页
const goToDetail = (coalMineId: number) => {
  showWarningPanel.value = false
  router.push(`/app/realtime/${coalMineId}`)
}

onMounted(() => {
  fetchCoalMines()
})

onActivated(() => {
  console.log('RealtimeOverview 页面激活')
})

onDeactivated(() => {
  console.log('RealtimeOverview 页面停用')
})

onUnmounted(() => {
  if (ws) {
    ws.close()
  }
})
</script>

<style scoped>
.realtime-overview {
  padding: 20px;
  min-height: calc(100vh - 140px);
}

.overview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.header-left h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.header-stats {
  display: flex;
  gap: 30px;
}

.stat-item {
  text-align: center;
}

.stat-label {
  display: block;
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
}

.text-green-500 { color: #22c55e; }
.text-orange-500 { color: #f97316; }
.text-red-500 { color: #dc2626; }

.header-actions {
  display: flex;
  gap: 10px;
}

.coal-mine-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 20px;
}

.coal-mine-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s ease;
  border-left: 4px solid #22c55e;
}

.coal-mine-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.coal-mine-card.updating {
  animation: pulse 0.5s ease;
}

@keyframes pulse {
  0% { box-shadow: 0 0 0 0 rgba(34, 197, 94, 0.4); }
  50% { box-shadow: 0 0 0 10px rgba(34, 197, 94, 0); }
  100% { box-shadow: 0 0 0 0 rgba(34, 197, 94, 0); }
}

.coal-mine-card.updating.danger {
  animation: pulse-danger 0.5s ease;
}

@keyframes pulse-danger {
  0% { box-shadow: 0 0 0 0 rgba(220, 38, 38, 0.4); }
  50% { box-shadow: 0 0 0 10px rgba(220, 38, 38, 0); }
  100% { box-shadow: 0 0 0 0 rgba(220, 38, 38, 0); }
}

.coal-mine-card.updating.warning {
  animation: pulse-warning 0.5s ease;
}

@keyframes pulse-warning {
  0% { box-shadow: 0 0 0 0 rgba(249, 115, 22, 0.4); }
  50% { box-shadow: 0 0 0 10px rgba(249, 115, 22, 0); }
  100% { box-shadow: 0 0 0 0 rgba(249, 115, 22, 0); }
}

.coal-mine-card.warning {
  border-left-color: #f97316;
}

.coal-mine-card.danger {
  border-left-color: #dc2626;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 15px;
}

.mine-info {
  flex: 1;
}

.mine-info h3 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.mine-location {
  margin: 4px 0 0;
  font-size: 12px;
  color: #999;
}

.card-content {
  margin-bottom: 15px;
}

.risk-meter {
  height: 8px;
  background: #f0f0f0;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 8px;
}

.risk-bar {
  height: 100%;
  border-radius: 4px;
  transition: width 0.3s ease;
}

.risk-value {
  font-size: 12px;
  color: #666;
}

.loading-text {
  color: #999;
  font-size: 12px;
}

.value.loading {
  color: #ccc;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}

.key-data {
  display: flex;
  gap: 15px;
}

.data-item {
  text-align: center;
}

.data-item .label {
  display: block;
  font-size: 11px;
  color: #999;
}

.data-item .value {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.empty-state {
  text-align: center;
  padding: 60px;
  color: #999;
}

.empty-state p {
  margin-top: 10px;
}

.loading-state {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 20px;
  padding: 20px 0;
}

/* 警告信息面板样式 */
.warning-panel {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.warning-panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
  margin-bottom: 15px;
}

.warning-panel-header.warning-header {
  color: #f97316;
}

.warning-panel-header span {
  font-size: 14px;
}

.no-warnings {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}

.no-warnings p {
  margin-top: 10px;
}

.warning-item {
  background: #fffbeb;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 12px;
  border-left: 3px solid #f97316;
  cursor: pointer;
  transition: all 0.2s;
}

.warning-item:hover {
  transform: translateX(4px);
}

.warning-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.warning-time {
  font-size: 12px;
  color: #999;
}

.warning-coalmine {
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.warning-message {
  font-size: 13px;
  color: #666;
  margin-bottom: 8px;
}

.warning-detail {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #999;
}

.click-hint {
  font-size: 12px;
  color: #3b82f6;
  margin-top: 8px;
}
</style>
