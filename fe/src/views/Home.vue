<template>
  <div class="space-y-6">
    <!-- 统计卡片 -->
    <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
      <div v-for="stat in statCards" :key="stat.label"
        class="bg-white rounded-xl p-5 shadow-sm hover:shadow-md transition-shadow border border-gray-100">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-gray-500">{{ stat.label }}</p>
            <p class="text-3xl font-bold mt-1" :class="stat.color">{{ stat.value }}</p>
          </div>
          <div :class="stat.bgColor" class="w-12 h-12 rounded-xl flex items-center justify-center">
            <el-icon :size="24" :style="{ color: stat.iconColor }">
              <component :is="stat.icon" />
            </el-icon>
          </div>
        </div>
        <div class="mt-3 flex items-center text-xs" :class="stat.trendColor">
          <span>{{ stat.trend }}</span>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <!-- 事故类型分布 -->
      <div class="bg-white rounded-xl p-6 shadow-sm border border-gray-100">
        <h3 class="text-base font-semibold text-gray-800 mb-4">事故类型分布</h3>
        <div ref="typeChartRef" class="h-72"></div>
      </div>

      <!-- 事故严重程度统计 -->
      <div class="bg-white rounded-xl p-6 shadow-sm border border-gray-100">
        <h3 class="text-base font-semibold text-gray-800 mb-4">事故严重程度统计</h3>
        <div ref="severityChartRef" class="h-72"></div>
      </div>

      <!-- 月度事故趋势 -->
      <div class="bg-white rounded-xl p-6 shadow-sm border border-gray-100">
        <h3 class="text-base font-semibold text-gray-800 mb-4">月度事故趋势</h3>
        <div ref="monthlyChartRef" class="h-72"></div>
      </div>

      <!-- 最新事故记录 -->
      <div class="bg-white rounded-xl p-6 shadow-sm border border-gray-100">
        <div class="flex items-center justify-between mb-4">
          <h3 class="text-base font-semibold text-gray-800">最新事故记录</h3>
          <router-link to="/accidents" class="text-sm text-blue-500 hover:text-blue-600">查看全部 →</router-link>
        </div>
        <div class="space-y-3">
          <div v-for="accident in latestAccidents" :key="accident.id"
            class="flex items-center justify-between p-3 rounded-lg hover:bg-gray-50 transition-colors">
            <div class="flex items-center gap-3">
              <div class="w-2 h-2 rounded-full"
                :class="severityDot(accident.severity)"></div>
              <div>
                <p class="text-sm font-medium text-gray-800">{{ accident.accidentType }}</p>
                <p class="text-xs text-gray-400">{{ accident.accidentDate }}</p>
              </div>
            </div>
            <el-tag :type="statusType(accident.status)" size="small" effect="light">
              {{ accident.status }}
            </el-tag>
          </div>
          <div v-if="latestAccidents.length === 0" class="text-center py-8 text-gray-400 text-sm">
            暂无事故记录
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, computed } from 'vue'
import * as echarts from 'echarts'
import { OfficeBuilding, WarnTriangleFilled, DataAnalysis, User } from '@element-plus/icons-vue'
import { getDashboardStats, getAccidentTypeStats, getAccidentSeverityStats, getMonthlyAccidentStats } from '../api'

const typeChartRef = ref<HTMLElement>()
const severityChartRef = ref<HTMLElement>()
const monthlyChartRef = ref<HTMLElement>()
let typeChart: any, severityChart: any, monthlyChart: any

const stats = ref({
  totalMines: 0,
  totalAccidents: 0,
  totalPersonnel: 0,
  unhandledAccidents: 0,
  processingAccidents: 0
})
const latestAccidents = ref<any[]>([])

const statCards = computed(() => [
  { label: '煤矿数量', value: stats.value.totalMines, icon: OfficeBuilding, color: 'text-blue-600', bgColor: 'bg-blue-50', iconColor: '#3b82f6', trend: '安全生产中', trendColor: 'text-green-500' },
  { label: '事故总数', value: stats.value.totalAccidents, icon: WarnTriangleFilled, color: 'text-red-600', bgColor: 'bg-red-50', iconColor: '#ef4444', trend: `未处理: ${stats.value.unhandledAccidents}起`, trendColor: 'text-orange-500' },
  { label: '处理中事故', value: stats.value.processingAccidents, icon: DataAnalysis, color: 'text-amber-600', bgColor: 'bg-amber-50', iconColor: '#f59e0b', trend: '闭环推进中', trendColor: 'text-orange-500' },
  { label: '人员数量', value: stats.value.totalPersonnel, icon: User, color: 'text-green-600', bgColor: 'bg-green-50', iconColor: '#10b981', trend: '在职人员管理', trendColor: 'text-green-500' }
])

const severityDot = (s: string) => {
  const m: any = { '特别严重': 'bg-red-500', '严重': 'bg-orange-500', '中度': 'bg-yellow-500', '轻微': 'bg-blue-400' }
  return m[s] || 'bg-gray-400'
}
const statusType = (s: string) => {
  const m: any = { '已处理': 'success', '处理中': 'warning', '未处理': 'danger' }
  return m[s] || 'info'
}

const loadData = async () => {
  try {
    const [dashRes, typeRes, sevRes, monthRes]: any[] = await Promise.all([
      getDashboardStats(), getAccidentTypeStats(), getAccidentSeverityStats(), getMonthlyAccidentStats()
    ])
    stats.value = {
      totalMines: dashRes.data?.totalMines ?? 0,
      totalAccidents: dashRes.data?.totalAccidents ?? 0,
      totalPersonnel: dashRes.data?.totalPersonnel ?? 0,
      unhandledAccidents: dashRes.data?.unhandledAccidents ?? 0,
      processingAccidents: dashRes.data?.processingAccidents ?? 0
    }
    latestAccidents.value = dashRes.data.latestAccidents || []

    // 事故类型饼图
    if (typeChart && typeRes.data) {
      typeChart.setOption({
        tooltip: { trigger: 'item' },
        color: ['#ef4444', '#f59e0b', '#3b82f6', '#10b981', '#8b5cf6', '#ec4899'],
        series: [{
          type: 'pie', radius: ['40%', '70%'], avoidLabelOverlap: false,
          itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
          label: { show: true, formatter: '{b}: {c}起' },
          data: typeRes.data.map((d: any) => ({
            name: d.name ?? d.type,
            value: d.value ?? d.count
          }))
        }]
      })
    }

    // 严重程度柱状图
    if (severityChart && sevRes.data) {
      severityChart.setOption({
        tooltip: { trigger: 'axis' },
        color: ['#3b82f6', '#f59e0b', '#f97316', '#ef4444'],
        grid: { left: 50, right: 20, top: 20, bottom: 30 },
        xAxis: { type: 'category', data: sevRes.data.map((d: any) => d.name ?? d.severity) },
        yAxis: { type: 'value', minInterval: 1 },
        series: [{
          type: 'bar', barWidth: 40, data: sevRes.data.map((d: any) => d.value ?? d.count),
          itemStyle: { borderRadius: [6, 6, 0, 0] }
        }]
      })
    }

    // 月度趋势折线图
    if (monthlyChart && monthRes.data) {
      monthlyChart.setOption({
        tooltip: { trigger: 'axis' },
        color: ['#ef4444'],
        grid: { left: 50, right: 20, top: 20, bottom: 30 },
        xAxis: { type: 'category', data: monthRes.data.map((d: any) => d.month), boundaryGap: false },
        yAxis: { type: 'value', minInterval: 1 },
        series: [{
          type: 'line', smooth: true, data: monthRes.data.map((d: any) => d.count),
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(239,68,68,0.3)' }, { offset: 1, color: 'rgba(239,68,68,0.02)' }
          ]) },
          itemStyle: { color: '#ef4444' }
        }]
      })
    }
  } catch (e) { /* handled by interceptor */ }
}

onMounted(() => {
  if (typeChartRef.value) typeChart = echarts.init(typeChartRef.value)
  if (severityChartRef.value) severityChart = echarts.init(severityChartRef.value)
  if (monthlyChartRef.value) monthlyChart = echarts.init(monthlyChartRef.value)
  loadData()
  window.addEventListener('resize', () => {
    typeChart?.resize(); severityChart?.resize(); monthlyChart?.resize()
  })
})

onBeforeUnmount(() => {
  typeChart?.dispose(); severityChart?.dispose(); monthlyChart?.dispose()
})
</script>
