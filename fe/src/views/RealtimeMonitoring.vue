<template>
  <div class="realtime-page">
    <!-- 返回按钮和煤矿名称 -->
    <div class="page-header mb-4">
      <el-button :icon="ArrowLeft" @click="goBack">返回概览</el-button>
      <div class="mine-title">
        <el-icon :size="24"><OfficeBuilding /></el-icon>
        <span>{{ coalMineName || '煤矿实时监测' }}</span>
      </div>
      <!-- 当前时间显示 -->
      <div class="current-time">
        <el-icon><Clock /></el-icon>
        <span>{{ currentTime }}</span>
      </div>
    </div>

    <!-- 智能预警卡片 -->
    <div class="smart-warning-card mb-4" :class="'risk-bg-' + riskLevel">
      <div class="smart-header">
        <el-icon :size="24"><MagicStick /></el-icon>
        <span class="smart-title">智能预警分析</span>
        <el-tag :type="riskType" size="small">{{ riskLabel }}</el-tag>
        <el-tag v-if="currentAnomalyScore !== null" type="info" size="small">
          异常分数: {{ currentAnomalyScore.toFixed(3) }}
        </el-tag>
      </div>
      <div class="smart-content">
        <div class="risk-meter">
          <div class="risk-bar" :style="{ width: riskLevel + '%', background: riskColor }"></div>
        </div>
        <div class="risk-value">{{ riskLevel }}</div>
      </div>
      <div class="smart-suggestions">
        <div v-if="currentSuggestions.length === 0" class="suggestion-ok">
          <el-icon><CircleCheck /></el-icon> 系统运行正常
        </div>
        <div v-for="(suggestion, index) in currentSuggestions" :key="index" class="suggestion-item">
          <el-icon><Warning /></el-icon> {{ suggestion }}
        </div>
      </div>
    </div>

    <!-- 气体监测卡片 -->
    <div class="section-title mb-2">
      <el-icon><WindPower /></el-icon>
      气体监测
    </div>
    <div class="grid grid-cols-5 gap-3 mb-4">
      <div class="stat-card">
        <div class="stat-icon bg-blue-500"><el-icon><DataAnalysis /></el-icon></div>
        <div class="stat-content">
          <div class="stat-value">{{ realtimeData.gasConcentration?.toFixed(2) || '0.00' }}%</div>
          <div class="stat-label">瓦斯(CH₄)</div>
        </div>
        <div class="stat-status" :class="getWarningClass('gas')">{{ getWarningLabel('gas') }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon bg-red-500"><el-icon><WarningFilled /></el-icon></div>
        <div class="stat-content">
          <div class="stat-value">{{ realtimeData.coConcentration?.toFixed(1) || '0.0' }} ppm</div>
          <div class="stat-label">一氧化碳(CO)</div>
        </div>
        <div class="stat-status" :class="getWarningClass('co')">{{ getWarningLabel('co') }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon bg-green-500"><el-icon><Cloudy /></el-icon></div>
        <div class="stat-content">
          <div class="stat-value">{{ realtimeData.oxygenConcentration?.toFixed(1) || '0.0' }}%</div>
          <div class="stat-label">氧气(O₂)</div>
        </div>
        <div class="stat-status" :class="getWarningClass('oxygen')">{{ getWarningLabel('oxygen') }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon bg-purple-500"><el-icon><Sunny /></el-icon></div>
        <div class="stat-content">
          <div class="stat-value">{{ realtimeData.co2Concentration?.toFixed(2) || '0.00' }}%</div>
          <div class="stat-label">二氧化碳(CO₂)</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon bg-yellow-500"><el-icon><Warning /></el-icon></div>
        <div class="stat-content">
          <div class="stat-value">{{ realtimeData.h2sConcentration?.toFixed(1) || '0.0' }} ppm</div>
          <div class="stat-label">硫化氢(H₂S)</div>
        </div>
      </div>
    </div>

    <!-- 环境与通风监测 -->
    <div class="grid grid-cols-2 gap-4 mb-4">
      <!-- 环境监测 -->
      <el-card shadow="never" class="chart-card">
        <template #header><div class="card-header"><span>环境监测</span></div></template>
        <div class="grid grid-cols-3 gap-4">
          <div class="env-item">
            <div class="env-label">温度</div>
            <div class="env-value">{{ realtimeData.temperature?.toFixed(1) || '0.0' }}°C</div>
            <div class="env-status" :class="getWarningClass('temperature')">{{ getWarningLabel('temperature') }}</div>
          </div>
          <div class="env-item">
            <div class="env-label">湿度</div>
            <div class="env-value">{{ realtimeData.humidity?.toFixed(1) || '0.0' }}%</div>
            <div class="env-status" :class="getWarningClass('humidity')">{{ getWarningLabel('humidity') }}</div>
          </div>
          <div class="env-item">
            <div class="env-label">压力</div>
            <div class="env-value">{{ realtimeData.pressure?.toFixed(2) || '0.00' }} MPa</div>
          </div>
        </div>
      </el-card>

      <!-- 通风监测 -->
      <el-card shadow="never" class="chart-card">
        <template #header><div class="card-header"><span>通风监测</span></div></template>
        <div class="grid grid-cols-4 gap-4">
          <div class="env-item">
            <div class="env-label">通风率</div>
            <div class="env-value">{{ realtimeData.ventilationRate?.toFixed(1) || '0.0' }}</div>
            <div class="env-status" :class="getWarningClass('ventilation')">{{ getWarningLabel('ventilation') }}</div>
          </div>
          <div class="env-item">
            <div class="env-label">风速</div>
            <div class="env-value">{{ realtimeData.windSpeed?.toFixed(1) || '0.0' }} m/s</div>
          </div>
          <div class="env-item">
            <div class="env-label">风压</div>
            <div class="env-value">{{ realtimeData.windPressure?.toFixed(0) || '0' }} Pa</div>
          </div>
          <div class="env-item">
            <div class="env-label">风机状态</div>
            <div class="env-value" :class="getFanStatusClass(realtimeData.fanStatus)">{{ getFanStatusText(realtimeData.fanStatus) }}</div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 顶板、水害、设备监测 -->
    <div class="grid grid-cols-3 gap-4 mb-4">
      <!-- 顶板监测 -->
      <el-card shadow="never" class="chart-card">
        <template #header><div class="card-header"><span>顶板与冲击地压监测</span></div></template>
        <div class="grid grid-cols-3 gap-3">
          <div class="env-item">
            <div class="env-label">顶板离层</div>
            <div class="env-value">{{ realtimeData.roofDisplacement?.toFixed(1) || '0.0' }} mm</div>
          </div>
          <div class="env-item">
            <div class="env-label">锚杆应力</div>
            <div class="env-value">{{ realtimeData.anchorStress?.toFixed(1) || '0.0' }} MPa</div>
          </div>
          <div class="env-item">
            <div class="env-label">微震事件</div>
            <div class="env-value">{{ realtimeData.microseismicCount || 0 }} 次</div>
          </div>
        </div>
        <div ref="roofChartRef" class="chart-container" style="height: 120px; margin-top: 10px;"></div>
      </el-card>

      <!-- 水害监测 -->
      <el-card shadow="never" class="chart-card">
        <template #header><div class="card-header"><span>水害监测</span></div></template>
        <div class="grid grid-cols-2 gap-4">
          <div class="env-item">
            <div class="env-label">涌水量</div>
            <div class="env-value">{{ realtimeData.waterInflow?.toFixed(1) || '0.0' }} m³/h</div>
          </div>
          <div class="env-item">
            <div class="env-label">水仓水位</div>
            <div class="env-value">{{ realtimeData.waterLevel?.toFixed(2) || '0.00' }} m</div>
          </div>
        </div>
        <div ref="waterChartRef" class="chart-container" style="height: 120px; margin-top: 10px;"></div>
      </el-card>

      <!-- 设备安全监测 -->
      <el-card shadow="never" class="chart-card">
        <template #header><div class="card-header"><span>设备安全监测</span></div></template>
        <div class="grid grid-cols-2 gap-3">
          <div class="env-item">
            <div class="env-label">采煤机电流</div>
            <div class="env-value">{{ realtimeData.shearerCurrent?.toFixed(1) || '0.0' }} A</div>
          </div>
          <div class="env-item">
            <div class="env-label">采煤机温度</div>
            <div class="env-value">{{ realtimeData.shearerTemperature?.toFixed(1) || '0.0' }}°C</div>
          </div>
          <div class="env-item">
            <div class="env-label">输送带状态</div>
            <div class="env-value" :class="getConveyorStatusClass(realtimeData.conveyorStatus)">{{ getConveyorStatusText(realtimeData.conveyorStatus) }}</div>
          </div>
          <div class="env-item">
            <div class="env-label">提升机速度</div>
            <div class="env-value">{{ realtimeData.winchSpeed?.toFixed(1) || '0.0' }} m/s</div>
          </div>
          <div class="env-item">
            <div class="env-label">电压</div>
            <div class="env-value">{{ realtimeData.voltage?.toFixed(0) || '0' }} V</div>
          </div>
          <div class="env-item">
            <div class="env-label">电流</div>
            <div class="env-value">{{ realtimeData.electricCurrent?.toFixed(1) || '0.0' }} A</div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 图表区域 -->
    <div class="grid grid-cols-2 gap-4 mb-4">
      <el-card class="chart-card" shadow="never">
        <template #header>
          <div class="card-header"><span>瓦斯浓度趋势</span><el-tag :type="gasWarningType" size="small">{{ gasWarningText }}</el-tag></div>
        </template>
        <div ref="gasChartRef" class="chart-container"></div>
      </el-card>
      <el-card class="chart-card" shadow="never">
        <template #header>
          <div class="card-header"><span>一氧化碳趋势</span></div>
        </template>
        <div ref="coChartRef" class="chart-container"></div>
      </el-card>
    </div>

    <div class="grid grid-cols-3 gap-4 mb-4">
      <el-card class="chart-card" shadow="never">
        <template #header><div class="card-header"><span>温度趋势</span></div></template>
        <div ref="tempChartRef" class="chart-container"></div>
      </el-card>
      <el-card class="chart-card" shadow="never">
        <template #header><div class="card-header"><span>湿度趋势</span></div></template>
        <div ref="humidityChartRef" class="chart-container"></div>
      </el-card>
      <el-card class="warning-card" shadow="never">
        <template #header>
          <div class="card-header">
            <span>预警信息</span>
            <el-badge :value="warningCount" :hidden="warningCount === 0" class="warning-badge">
              <el-icon :size="20"><WarningFilled /></el-icon>
            </el-badge>
          </div>
        </template>
        <div class="warning-list">
          <div v-if="warningList.length === 0" class="no-warning">
            <el-icon :size="48" color="#67c23a"><CircleCheckFilled /></el-icon>
            <p>当前无预警</p>
          </div>
          <div v-for="(item, index) in warningList" :key="index" class="warning-item" :class="'warning-' + item.level">
            <div class="warning-header">
              <el-tag :type="item.level === 4 ? 'danger' : item.level === 3 ? 'warning' : 'info'" size="small">
                {{ WARNING_LABELS[item.level] }}
              </el-tag>
              <span class="warning-time">{{ item.time }}</span>
            </div>
            <div class="warning-content">{{ item.message }}</div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 连接状态 -->
    <div class="connection-status" :class="wsConnected ? 'connected' : 'disconnected'">
      <el-icon><Connection /></el-icon>
      <span>{{ wsConnected ? '实时连接中' : '连接断开' }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed, nextTick } from 'vue'
import * as echarts from 'echarts'
import { useRoute, useRouter } from 'vue-router'
import { DataAnalysis, Cloudy, PartlyCloudy, WindPower, WarningFilled, CircleCheckFilled, Connection, MagicStick, Sunny, Warning, OfficeBuilding, ArrowLeft, Clock, CircleCheck } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const coalMineId = computed(() => Number(route.params.id) || 1)
const coalMineName = ref('')

// 当前时间
const currentTime = ref('')
let timeInterval: any = null

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false
  })
}

const WS_URL = computed(() => `ws://localhost:8080/ws/monitoring/${coalMineId.value}`)
let ws: WebSocket | null = null
const wsConnected = ref(false)

// 实时数据 - 完整结构
const realtimeData = ref<any>({
  gasConcentration: 0,      // 瓦斯浓度
  coConcentration: 0,       // 一氧化碳
  oxygenConcentration: 0,   // 氧气
  co2Concentration: 0,      // 二氧化碳
  h2sConcentration: 0,      // 硫化氢
  temperature: 0,           // 温度
  humidity: 0,               // 湿度
  pressure: 0,              // 压力
  ventilationRate: 0,       // 通风率
  windSpeed: 0,             // 风速
  windPressure: 0,          // 风压
  fanStatus: 1,             // 风机状态
  smokeConcentration: 0,    // 烟雾浓度
  roofDisplacement: 0,     // 顶板离层
  anchorStress: 0,          // 锚杆应力
  microseismicCount: 0,     // 微震事件
  waterInflow: 0,           // 涌水量
  waterLevel: 0,            // 水仓水位
  shearerCurrent: 0,        // 采煤机电流
  shearerTemperature: 0,   // 采煤机温度
  conveyorStatus: 0,        // 输送带状态
  winchSpeed: 0,            // 提升机速度
  voltage: 0,               // 电压
  electricCurrent: 0,       // 电流
  dustConcentration: 0,     // 粉尘浓度
  isNormal: true,
  coalMineId: 1,
  coalMineName: '',
  monitoringDate: ''
})

const historyData = ref<any[]>([])
const MAX_HISTORY = 30

// 预警阈值
const WARNING_THRESHOLDS = {
  gasConcentration: { normal: 0.5, blue: 1.0, yellow: 1.5, orange: 2.0 },
  coConcentration: { normal: 10, blue: 20, yellow: 35, orange: 50 },
  oxygenConcentration: { normal: 18, low: 16 },
  temperature: { normal: 35, blue: 40, yellow: 45, orange: 50 },
  humidity: { lowNormal: 40, highNormal: 70 },
  ventilationRate: { normal: 8.0, blue: 6.0, yellow: 4.0, orange: 2.0 }
}

const WARNING_LABELS = ['正常', '蓝色预警', '黄色预警', '橙色预警', '红色预警']
const WARNING_TYPES = ['', 'info', 'warning', 'warning', 'danger']
const WARNING_CLASSES = ['status-normal', 'status-blue', 'status-yellow', 'status-orange', 'status-red']

const getWarningLevel = (type: string) => {
  const data = realtimeData.value
  switch (type) {
    case 'gas':
      if (data.gasConcentration >= WARNING_THRESHOLDS.gasConcentration.orange) return 4
      if (data.gasConcentration >= WARNING_THRESHOLDS.gasConcentration.yellow) return 3
      if (data.gasConcentration >= WARNING_THRESHOLDS.gasConcentration.blue) return 2
      if (data.gasConcentration >= WARNING_THRESHOLDS.gasConcentration.normal) return 1
      return 0
    case 'co':
      if (data.coConcentration >= WARNING_THRESHOLDS.coConcentration.orange) return 4
      if (data.coConcentration >= WARNING_THRESHOLDS.coConcentration.yellow) return 3
      if (data.coConcentration >= WARNING_THRESHOLDS.coConcentration.blue) return 2
      if (data.coConcentration >= WARNING_THRESHOLDS.coConcentration.normal) return 1
      return 0
    case 'oxygen':
      if (data.oxygenConcentration < WARNING_THRESHOLDS.oxygenConcentration.low) return 4
      if (data.oxygenConcentration < 17) return 3
      return 0
    case 'temperature':
      if (data.temperature >= WARNING_THRESHOLDS.temperature.orange) return 4
      if (data.temperature >= WARNING_THRESHOLDS.temperature.yellow) return 3
      if (data.temperature >= WARNING_THRESHOLDS.temperature.blue) return 2
      if (data.temperature >= WARNING_THRESHOLDS.temperature.normal) return 1
      return 0
    case 'humidity':
      if (data.humidity < 10 || data.humidity > 95) return 3
      if (data.humidity < 20 || data.humidity > 90) return 2
      if (data.humidity < 30 || data.humidity > 80) return 1
      return 0
    case 'ventilation':
      if (data.ventilationRate < WARNING_THRESHOLDS.ventilationRate.orange) return 4
      if (data.ventilationRate < WARNING_THRESHOLDS.ventilationRate.yellow) return 3
      if (data.ventilationRate < WARNING_THRESHOLDS.ventilationRate.blue) return 2
      if (data.ventilationRate < WARNING_THRESHOLDS.ventilationRate.normal) return 1
      return 0
    default:
      return 0
  }
}

const getWarningClass = (type: string) => WARNING_CLASSES[getWarningLevel(type)]
const getWarningLabel = (type: string) => WARNING_LABELS[getWarningLevel(type)]

// 设备状态显示
const getFanStatusText = (status: number) => {
  if (status === 0) return '停止'
  if (status === 1) return '运行'
  return '故障'
}
const getFanStatusClass = (status: number) => {
  if (status === 2) return 'text-red-500'
  if (status === 0) return 'text-gray-500'
  return 'text-green-500'
}

const getConveyorStatusText = (status: number) => {
  if (status === 0) return '正常'
  if (status === 1) return '跑偏'
  return '打滑'
}
const getConveyorStatusClass = (status: number) => {
  if (status === 0) return 'text-green-500'
  return 'text-red-500'
}

// 图表引用
const gasChartRef = ref<HTMLDivElement | null>(null)
const coChartRef = ref<HTMLDivElement | null>(null)
const tempChartRef = ref<HTMLDivElement | null>(null)
const humidityChartRef = ref<HTMLDivElement | null>(null)
const roofChartRef = ref<HTMLDivElement | null>(null)
const waterChartRef = ref<HTMLDivElement | null>(null)

let gasChart: echarts.ECharts | null = null
let coChart: echarts.ECharts | null = null
let tempChart: echarts.ECharts | null = null
let humidityChart: echarts.ECharts | null = null
let roofChart: echarts.ECharts | null = null
let waterChart: echarts.ECharts | null = null

// 预警相关
const warningList = ref<any[]>([])
const warningCount = computed(() => warningList.value.length)

// 智能预警
const riskLevel = ref(0)
const currentSuggestions = ref<string[]>([])
const currentTrend = ref('')
const currentAnomalyScore = ref<number | null>(null)

const riskType = computed(() => {
  if (riskLevel.value >= 81) return 'danger'
  if (riskLevel.value >= 61) return 'warning'
  if (riskLevel.value >= 31) return 'info'
  return 'success'
})

const riskLabel = computed(() => {
  if (riskLevel.value >= 81) return '极高风险'
  if (riskLevel.value >= 61) return '高风险'
  if (riskLevel.value >= 31) return '中风险'
  if (riskLevel.value >= 1) return '低风险'
  return '安全'
})

const riskColor = computed(() => {
  if (riskLevel.value >= 81) return '#dc2626'
  if (riskLevel.value >= 61) return '#f97316'
  if (riskLevel.value >= 31) return '#eab308'
  return '#22c55e'
})

const gasWarningType = computed(() => WARNING_TYPES[getWarningLevel('gas')])
const gasWarningText = computed(() => WARNING_LABELS[getWarningLevel('gas')])

const initCharts = () => {
  const commonOptions = {
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', boundaryGap: false, axisLabel: { fontSize: 10 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
    animation: true
  }

  if (gasChartRef.value) {
    gasChart = echarts.init(gasChartRef.value)
    gasChart.setOption({ ...commonOptions, xAxis: { ...commonOptions.xAxis, data: [] }, series: [{ type: 'line', smooth: true, areaStyle: { opacity: 0.3 }, data: [], lineStyle: { width: 2 } }] })
  }
  if (coChartRef.value) {
    coChart = echarts.init(coChartRef.value)
    coChart.setOption({ ...commonOptions, xAxis: { ...commonOptions.xAxis, data: [] }, series: [{ type: 'line', smooth: true, areaStyle: { opacity: 0.3 }, data: [], lineStyle: { width: 2, color: '#ef4444' } }] })
  }
  if (tempChartRef.value) {
    tempChart = echarts.init(tempChartRef.value)
    tempChart.setOption({ ...commonOptions, xAxis: { ...commonOptions.xAxis, data: [] }, series: [{ type: 'line', smooth: true, areaStyle: { opacity: 0.3 }, data: [], lineStyle: { width: 2 } }] })
  }
  if (humidityChartRef.value) {
    humidityChart = echarts.init(humidityChartRef.value)
    humidityChart.setOption({ ...commonOptions, xAxis: { ...commonOptions.xAxis, data: [] }, series: [{ type: 'line', smooth: true, areaStyle: { opacity: 0.3 }, data: [], lineStyle: { width: 2 } }] })
  }
  if (roofChartRef.value) {
    roofChart = echarts.init(roofChartRef.value)
    roofChart.setOption({ ...commonOptions, xAxis: { ...commonOptions.xAxis, data: [] }, series: [{ type: 'bar', data: [], barWidth: '60%', itemStyle: { color: '#8b5cf6' } }], legend: { show: true, bottom: 0, textStyle: { fontSize: 10 } } })
  }
  if (waterChartRef.value) {
    waterChart = echarts.init(waterChartRef.value)
    waterChart.setOption({ ...commonOptions, xAxis: { ...commonOptions.xAxis, data: [] }, series: [{ type: 'line', smooth: true, areaStyle: { opacity: 0.3 }, data: [], lineStyle: { width: 2, color: '#06b6d4' } }] })
  }
}

const updateCharts = () => {
  const times = historyData.value.map(d => d.time)
  const gasData = historyData.value.map(d => d.gasConcentration)
  const coData = historyData.value.map(d => d.coConcentration)
  const tempData = historyData.value.map(d => d.temperature)
  const humidityData = historyData.value.map(d => d.humidity)
  const roofDisplacementData = historyData.value.map(d => d.roofDisplacement || 0)
  const anchorStressData = historyData.value.map(d => d.anchorStress || 0)
  const waterInflowData = historyData.value.map(d => d.waterInflow || 0)

  gasChart?.setOption({ xAxis: { data: times }, series: [{ data: gasData }] })
  coChart?.setOption({ xAxis: { data: times }, series: [{ data: coData }] })
  tempChart?.setOption({ xAxis: { data: times }, series: [{ data: tempData }] })
  humidityChart?.setOption({ xAxis: { data: times }, series: [{ data: humidityData }] })
  roofChart?.setOption({
    xAxis: { data: times },
    series: [
      { name: '顶板离层', data: roofDisplacementData },
      { name: '锚杆应力', data: anchorStressData }
    ]
  })
  waterChart?.setOption({ xAxis: { data: times }, series: [{ data: waterInflowData }] })
}

const handleNewData = (data: any) => {
  const monitoringData = data.monitoringData || data
  // 优先使用 warningAnalysis（旧格式），否则使用 anomalyResult（新格式-孤立森林）
  const warningAnalysis = data.warningAnalysis || data.anomalyResult

  realtimeData.value = monitoringData

  const time = new Date().toLocaleTimeString()
  historyData.value.push({
    time,
    gasConcentration: monitoringData.gasConcentration,
    coConcentration: monitoringData.coConcentration,
    temperature: monitoringData.temperature,
    humidity: monitoringData.humidity,
    ventilationRate: monitoringData.ventilationRate,
    roofDisplacement: monitoringData.roofDisplacement,
    anchorStress: monitoringData.anchorStress,
    waterInflow: monitoringData.waterInflow
  })

  if (historyData.value.length > MAX_HISTORY) {
    historyData.value.shift()
  }

  updateCharts()

  if (warningAnalysis) {
    updateSmartWarning(warningAnalysis, time)
  } else {
    checkWarnings(monitoringData, time)
  }
}

const updateSmartWarning = (analysis: any, time: string) => {
  riskLevel.value = analysis.currentRiskLevel || 0
  currentSuggestions.value = analysis.suggestions || []
  currentTrend.value = analysis.trendPrediction || ''
  currentAnomalyScore.value = analysis.anomalyScore || analysis.anomalyScore || null

  const riskScore = analysis.currentRiskLevel || 0
  let level = 0
  if (riskScore >= 81) level = 4
  else if (riskScore >= 61) level = 3
  else if (riskScore >= 31) level = 2
  else if (riskScore >= 1) level = 1

  if (level > 0 && analysis.suggestions) {
    const riskLabelText = level === 4 ? '极高风险' : level === 3 ? '高风险' : level === 2 ? '中风险' : '低风险'
    const newWarning = {
      level,
      message: `综合风险指数: ${riskScore} (${riskLabelText}) | 趋势: ${analysis.trendPrediction}`,
      time
    }

    if (warningList.value.length === 0 || warningList.value[0].message !== newWarning.message) {
      warningList.value = [newWarning, ...warningList.value].slice(0, 5)
    }
  }
}

const checkWarnings = (data: any, time: string) => {
  const warnings: any[] = []

  if (data.gasConcentration >= WARNING_THRESHOLDS.gasConcentration.orange) {
    warnings.push({ level: 4, message: `瓦斯浓度过高: ${data.gasConcentration.toFixed(2)}%`, time })
  } else if (data.gasConcentration >= WARNING_THRESHOLDS.gasConcentration.yellow) {
    warnings.push({ level: 3, message: `瓦斯浓度偏高: ${data.gasConcentration.toFixed(2)}%`, time })
  }

  if (data.coConcentration >= WARNING_THRESHOLDS.coConcentration.yellow) {
    warnings.push({ level: 3, message: `一氧化碳偏高: ${data.coConcentration.toFixed(1)} ppm`, time })
  }

  if (data.temperature >= WARNING_THRESHOLDS.temperature.orange) {
    warnings.push({ level: 4, message: `温度过高: ${data.temperature.toFixed(1)}°C`, time })
  }

  if (data.ventilationRate < WARNING_THRESHOLDS.ventilationRate.yellow) {
    warnings.push({ level: 3, message: `通风严重不足: ${data.ventilationRate.toFixed(1)}`, time })
  }

  if (warnings.length > 0) {
    warningList.value = [...warnings, ...warningList.value].slice(0, 5)
  }
}

const connectWebSocket = () => {
  if (ws) {
    ws.close()
  }
  try {
    ws = new WebSocket(WS_URL.value)

    ws.onopen = () => {
      wsConnected.value = true
      console.log('WebSocket连接成功')
      // 发送订阅消息，只订阅当前煤矿
      ws?.send(JSON.stringify({ type: 'subscribe', coalMineIds: [coalMineId.value] }))
    }

    ws.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        handleNewData(data)
      } catch (e) {
        console.error('解析数据失败:', e)
      }
    }

    ws.onclose = () => {
      wsConnected.value = false
      console.log('WebSocket连接断开，3秒后重连...')
      setTimeout(connectWebSocket, 3000)
    }

    ws.onerror = (error) => {
      console.error('WebSocket错误:', error)
    }
  } catch (e) {
    console.error('连接失败:', e)
    setTimeout(connectWebSocket, 3000)
  }
}

const goBack = () => {
  router.push('/app/realtime')
}

const fetchCoalMineName = async () => {
  try {
    const response = await fetch(`/api/coal-mines/${coalMineId.value}`)
    const data = await response.json()
    if (data.code === 200) {
      coalMineName.value = data.data.name
    }
  } catch (e) {
    console.error('获取煤矿名称失败:', e)
  }
}

onMounted(() => {
  fetchCoalMineName()
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
  nextTick(() => {
    initCharts()
    connectWebSocket()

    window.addEventListener('resize', () => {
      gasChart?.resize()
      coChart?.resize()
      tempChart?.resize()
      humidityChart?.resize()
      roofChart?.resize()
      waterChart?.resize()
    })
  })
})

onUnmounted(() => {
  if (ws) { ws.close() }
  if (timeInterval) { clearInterval(timeInterval) }
  gasChart?.dispose()
  coChart?.dispose()
  tempChart?.dispose()
  humidityChart?.dispose()
  roofChart?.dispose()
  waterChart?.dispose()
})
</script>

<style scoped>
.realtime-page { height: calc(100vh - 140px); overflow-y: auto; position: relative; }

.page-header { display: flex; align-items: center; gap: 20px; }
.mine-title { display: flex; align-items: center; gap: 8px; font-size: 18px; font-weight: 600; color: #333; }
.current-time { margin-left: auto; display: flex; align-items: center; gap: 8px; font-size: 14px; color: #666; background: #f5f7fa; padding: 8px 16px; border-radius: 20px; }

.section-title { display: flex; align-items: center; gap: 8px; font-size: 14px; font-weight: 600; color: #333; }

.smart-warning-card { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 12px; padding: 20px; color: white; transition: all 0.3s ease; }
.smart-warning-card.risk-bg-0 { background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%); }
.smart-warning-card.risk-bg-1, .smart-warning-card.risk-bg-2 { background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%); }
.smart-warning-card.risk-bg-3 { background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%); }
.smart-warning-card.risk-bg-4, .smart-warning-card.risk-bg-5 { background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%); animation: pulse-bg 2s infinite; }
@keyframes pulse-bg {
  0%, 100% { box-shadow: 0 0 0 0 rgba(239, 68, 68, 0.4); }
  50% { box-shadow: 0 0 20px 10px rgba(239, 68, 68, 0.2); }
}
.smart-header { display: flex; align-items: center; gap: 10px; margin-bottom: 15px; }
.smart-title { font-size: 16px; font-weight: 600; flex: 1; }
.smart-content { display: flex; align-items: center; gap: 20px; margin-bottom: 15px; }
.risk-meter { flex: 1; height: 12px; background: rgba(255, 255, 255, 0.3); border-radius: 6px; overflow: hidden; }
.risk-bar { height: 100%; border-radius: 6px; transition: width 0.3s ease; }
.risk-value { font-size: 32px; font-weight: bold; min-width: 60px; text-align: right; }
.smart-suggestions { background: rgba(255, 255, 255, 0.15); border-radius: 8px; padding: 12px; }
.suggestion-ok { color: #86efac; font-size: 14px; display: flex; align-items: center; gap: 6px; }
.suggestion-item { font-size: 13px; padding: 4px 0; color: rgba(255, 255, 255, 0.9); display: flex; align-items: center; gap: 6px; }

.stat-card { background: white; border-radius: 12px; padding: 16px; display: flex; align-items: center; gap: 12px; box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08); }
.stat-icon { width: 44px; height: 44px; border-radius: 10px; display: flex; align-items: center; justify-content: center; color: white; }
.stat-content { flex: 1; }
.stat-value { font-size: 18px; font-weight: bold; color: #333; }
.stat-label { font-size: 12px; color: #999; margin-top: 2px; }
.stat-status { padding: 3px 10px; border-radius: 12px; font-size: 11px; font-weight: 500; }

.status-normal { background: #f0f9eb; color: #67c23a; }
.status-blue { background: #ecf5ff; color: #409eff; }
.status-yellow { background: #fdf6ec; color: #e6a23c; }
.status-orange { background: #fef0f0; color: #f56c6c; }
.status-red { background: #fef0f0; color: #dc2626; }

.chart-card { border-radius: 12px; }
.card-header { display: flex; justify-content: space-between; align-items: center; font-weight: 600; }
.chart-container { height: 180px; }

.env-item { text-align: center; padding: 8px; }
.env-label { font-size: 12px; color: #999; margin-bottom: 4px; }
.env-value { font-size: 14px; font-weight: 600; color: #333; }
.env-status { font-size: 10px; padding: 2px 6px; border-radius: 8px; margin-top: 2px; display: inline-block; }
.text-green-500 { color: #22c55e; }
.text-red-500 { color: #ef4444; }
.text-gray-500 { color: #6b7280; }

.warning-card { border-radius: 12px; }
.warning-badge { margin-left: 8px; }
.warning-list { max-height: 200px; overflow-y: auto; }
.no-warning { text-align: center; padding: 40px 0; color: #67c23a; }
.no-warning p { margin-top: 10px; color: #999; }
.warning-item { padding: 10px; border-radius: 8px; margin-bottom: 8px; background: #f5f7fa; }
.warning-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px; }
.warning-time { font-size: 12px; color: #999; }
.warning-content { font-size: 13px; color: #666; }
.warning-4 .warning-content { color: #dc2626; font-weight: 500; }
.warning-3 .warning-content { color: #f56c6c; }
.warning-2 .warning-content { color: #e6a23c; }

.connection-status { position: fixed; bottom: 20px; right: 20px; padding: 8px 16px; border-radius: 20px; display: flex; align-items: center; gap: 8px; font-size: 13px; z-index: 100; }
.connection-status.connected { background: #f0f9eb; color: #67c23a; }
.connection-status.disconnected { background: #fef0f0; color: #f56c6c; }
</style>