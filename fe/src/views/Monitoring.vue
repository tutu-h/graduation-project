<template>
  <div class="page-wrap">
    <div class="page-header">
      <div>
        <h2 class="page-title">监测数据管理</h2>
        <p class="page-subtitle">实时采集瓦斯、温度、湿度等关键安全参数</p>
      </div>
      <div class="flex gap-2">
        <el-button type="primary" class="primary-btn" @click="openAddModal">新增监测数据</el-button>
        <el-button type="success" @click="openImportDialog">导入数据</el-button>
        <el-button type="warning" @click="handleTrainModel" :loading="training">训练模型</el-button>
      </div>
    </div>

    <!-- 导入CSV对话框 -->
    <el-dialog v-model="showImport" title="导入CSV监测数据" width="600px" destroy-on-close>
      <div class="import-info">
        <el-alert type="info" :closable="false" style="margin-bottom:16px">
          <template #title>
            支持 Mendeley 煤矿监测数据集 (DOI: 10.1016/j.dib.2021.107457) 等CSV格式<br/>
            系统会自动映射列名，缺失的指标使用正常范围默认值填充
          </template>
        </el-alert>
        <el-form label-width="100px">
          <el-form-item label="目标煤矿" required>
            <el-select v-model="importCoalMineId" placeholder="选择导入到哪个煤矿" class="w-full">
              <el-option v-for="mine in coalMines" :key="mine.id" :label="mine.name" :value="mine.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="选择CSV文件" required>
            <el-upload
              ref="uploadRef"
              :auto-upload="false"
              :limit="1"
              accept=".csv"
              :on-change="handleFileChange"
              :on-remove="handleFileRemove"
            >
              <el-button type="primary">选择文件</el-button>
              <template #tip>
                <div class="el-upload__tip">仅支持 .csv 格式文件</div>
              </template>
            </el-upload>
          </el-form-item>
        </el-form>
        <div v-if="importResult" class="import-result" style="margin-top:12px">
          <el-alert :type="importResult.errorMessage ? 'error' : 'success'" :closable="false">
            <template #title>
              <span v-if="importResult.errorMessage">{{ importResult.errorMessage }}</span>
              <span v-else>
                导入完成！成功 {{ importResult.successCount }} 条，失败 {{ importResult.failedCount }} 条
              </span>
            </template>
          </el-alert>
        </div>
      </div>
      <template #footer>
        <el-button @click="showImport = false">关闭</el-button>
        <el-button type="primary" @click="handleImport" :loading="importing">
          {{ importing ? '导入中...' : '开始导入' }}
        </el-button>
      </template>
    </el-dialog>

    <el-card class="table-card" shadow="never">
      <div class="mb-4 flex gap-3 flex-wrap">
        <el-select v-model="query.coalMineId" clearable placeholder="选择煤矿" style="width: 160px" @change="loadData">
          <el-option v-for="mine in coalMines" :key="mine.id" :label="mine.name" :value="mine.id" />
        </el-select>
        <el-date-picker
          v-model="query.startDate"
          type="datetime"
          placeholder="开始时间"
          value-format="YYYY-MM-DD HH:mm"
          clearable
          style="width: 180px"
        />
        <span>-</span>
        <el-date-picker
          v-model="query.endDate"
          type="datetime"
          placeholder="结束时间"
          value-format="YYYY-MM-DD HH:mm"
          clearable
          style="width: 180px"
        />
        <el-select v-model="query.isNormal" clearable placeholder="状态" style="width: 120px">
          <el-option label="正常" :value="true" />
          <el-option label="异常" :value="false" />
        </el-select>
        <el-select v-model="query.warningLevel" clearable placeholder="预警等级" style="width: 120px">
          <el-option label="蓝色预警" :value="1" />
          <el-option label="黄色预警" :value="2" />
          <el-option label="橙色预警" :value="3" />
          <el-option label="红色预警" :value="4" />
        </el-select>
        <el-button type="primary" @click="() => { currentPage = 1; loadData() }">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>

      <el-table :data="pagedMonitoringData" stripe v-loading="loading">
        <el-table-column label="序号" width="70" type="index" :index="getIndex" />
        <el-table-column label="监测时间" min-width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.monitoringDate) }}
          </template>
        </el-table-column>
        <el-table-column label="煤矿" min-width="120">
          <template #default="{ row }">
            <span>{{ getCoalMineName(row.coalMineId) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="gasConcentration" label="瓦斯(%)" min-width="90" />
        <el-table-column prop="coConcentration" label="CO(ppm)" min-width="90" />
        <el-table-column prop="temperature" label="温度(°C)" min-width="90" />
        <el-table-column prop="humidity" label="湿度(%)" min-width="90" />
        <el-table-column prop="pressure" label="压力(MPa)" min-width="100" />
        <el-table-column prop="ventilationRate" label="通风率" min-width="90" />
        <el-table-column prop="oxygenConcentration" label="氧气(%)" min-width="90" />
        <el-table-column label="预警等级" width="100" fixed="right">
          <template #default="{ row }">
            <el-tag :type="WARNING_TYPES[getWarningLevel(row)]">{{ WARNING_LABELS[getWarningLevel(row)] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetailModal(row)">详情</el-button>
            <el-button link type="primary" @click="openEditModal(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="mt-4 flex justify-end">
        <el-pagination
          :current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          :page-sizes="[5, 10, 20]"
          layout="total, sizes, prev, pager, next"
          @current-change="(v) => { currentPage = v; loadData() }"
          @size-change="(v) => { pageSize = v; loadData() }"
        />
      </div>
    </el-card>

    <el-dialog v-model="showModal" :title="isEditing ? '编辑监测数据' : '新增监测数据'" width="760px" destroy-on-close>
      <el-form :model="formData" label-width="110px">
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="选择煤矿" required>
            <el-select v-model="formData.coalMineId" placeholder="请选择煤矿" class="w-full">
              <el-option v-for="mine in coalMines" :key="mine.id" :label="mine.name" :value="mine.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="监测日期" required><el-date-picker v-model="formData.monitoringDate" type="datetime" value-format="YYYY-MM-DD HH:mm" class="w-full" /></el-form-item>
          <el-form-item label="瓦斯浓度"><el-input-number v-model="formData.gasConcentration" :step="0.01" :min="0" class="w-full" /></el-form-item>
          <el-form-item label="温度"><el-input-number v-model="formData.temperature" :step="0.1" class="w-full" /></el-form-item>
          <el-form-item label="湿度"><el-input-number v-model="formData.humidity" :step="0.1" :min="0" class="w-full" /></el-form-item>
          <el-form-item label="压力"><el-input-number v-model="formData.pressure" :step="0.01" :min="0" class="w-full" /></el-form-item>
          <el-form-item label="通风率"><el-input-number v-model="formData.ventilationRate" :step="0.1" :min="0" class="w-full" /></el-form-item>
          <el-form-item label="状态">
            <el-select v-model="formData.isNormal" class="w-full">
              <el-option label="正常" :value="true" />
              <el-option label="异常" :value="false" />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="备注"><el-input v-model="formData.notes" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showModal = false">取消</el-button>
        <el-button type="primary" @click="saveMonitoringData">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="showDetail" title="监测数据详情" width="800px" destroy-on-close>
      <div v-if="detailData" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="监测时间">{{ formatDateTime(detailData.monitoringDate) }}</el-descriptions-item>
          <el-descriptions-item label="煤矿">{{ getCoalMineName(detailData.coalMineId) }}</el-descriptions-item>
          <el-descriptions-item label="瓦斯浓度">{{ detailData.gasConcentration }}%</el-descriptions-item>
          <el-descriptions-item label="一氧化碳">{{ detailData.coConcentration }} ppm</el-descriptions-item>
          <el-descriptions-item label="氧气浓度">{{ detailData.oxygenConcentration }}%</el-descriptions-item>
          <el-descriptions-item label="二氧化碳">{{ detailData.co2Concentration }}%</el-descriptions-item>
          <el-descriptions-item label="硫化氢">{{ detailData.h2sConcentration }} ppm</el-descriptions-item>
          <el-descriptions-item label="温度">{{ detailData.temperature }}°C</el-descriptions-item>
          <el-descriptions-item label="湿度">{{ detailData.humidity }}%</el-descriptions-item>
          <el-descriptions-item label="压力">{{ detailData.pressure }} MPa</el-descriptions-item>
          <el-descriptions-item label="通风率">{{ detailData.ventilationRate }}</el-descriptions-item>
          <el-descriptions-item label="风速">{{ detailData.windSpeed }} m/s</el-descriptions-item>
          <el-descriptions-item label="风压">{{ detailData.windPressure }} Pa</el-descriptions-item>
          <el-descriptions-item label="风机状态">
            <el-tag :type="detailData.fanStatus === 1 ? 'success' : detailData.fanStatus === 2 ? 'danger' : 'info'">
              {{ detailData.fanStatus === 0 ? '停止' : detailData.fanStatus === 1 ? '运行' : '故障' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="烟雾浓度">{{ detailData.smokeConcentration }}</el-descriptions-item>
          <el-descriptions-item label="顶板离层">{{ detailData.roofDisplacement }} mm</el-descriptions-item>
          <el-descriptions-item label="锚杆应力">{{ detailData.anchorStress }} MPa</el-descriptions-item>
          <el-descriptions-item label="微震事件">{{ detailData.microseismicCount }} 次</el-descriptions-item>
          <el-descriptions-item label="涌水量">{{ detailData.waterInflow }} m³/h</el-descriptions-item>
          <el-descriptions-item label="水仓水位">{{ detailData.waterLevel }} m</el-descriptions-item>
          <el-descriptions-item label="采煤机电流">{{ detailData.shearerCurrent }} A</el-descriptions-item>
          <el-descriptions-item label="采煤机温度">{{ detailData.shearerTemperature }}°C</el-descriptions-item>
          <el-descriptions-item label="输送带状态">
            <el-tag :type="detailData.conveyorStatus === 0 ? 'success' : 'danger'">
              {{ detailData.conveyorStatus === 0 ? '正常' : detailData.conveyorStatus === 1 ? '跑偏' : '打滑' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="提升机速度">{{ detailData.winchSpeed }} m/s</el-descriptions-item>
          <el-descriptions-item label="电压">{{ detailData.voltage }} V</el-descriptions-item>
          <el-descriptions-item label="电流">{{ detailData.electricCurrent }} A</el-descriptions-item>
          <el-descriptions-item label="粉尘浓度">{{ detailData.dustConcentration }}</el-descriptions-item>
          <el-descriptions-item label="预警等级">
            <el-tag v-if="detailData.warningLevel" :type="WARNING_TYPES[detailData.warningLevel]">
              {{ WARNING_LABELS[detailData.warningLevel] }}
            </el-tag>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="异常分数">
            {{ detailData.anomalyScore ? detailData.anomalyScore.toFixed(3) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="预警描述" :span="2">{{ detailData.warningDesc || '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getWarningLevel(detailData) > 0 ? 'danger' : 'success'">
              {{ detailData.isNormal ? '正常' : '异常' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="备注">{{ detailData.notes || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="showDetail = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllMonitoringData, createMonitoringData, updateMonitoringData, deleteMonitoringData as deleteMonitoringDataApi, getMonitoringDataByCoalMine, getAllCoalMines, importCsvData, trainModel, getModelStatus } from '../api'

// ==================== 预警规则阈值配置 ====================
const WARNING_THRESHOLDS = {
  // 瓦斯浓度(%)：煤矿安全规程规定，矿井空气中瓦斯含量不得超过0.5%
  gasConcentration: {
    normal: 0.5,
    blue: 1.0,    // 蓝色预警
    yellow: 1.5,  // 黄色预警
    orange: 2.0,  // 橙色预警
    // 红色预警: > orange
  },
  // 温度(°C)：地下作业环境温度一般不超过35°C
  temperature: {
    normal: 35,
    blue: 40,
    yellow: 45,
    orange: 50,
    // 红色预警: > 50
  },
  // 湿度(%)：最佳工作环境湿度40-70%
  humidity: {
    lowNormal: 40,
    highNormal: 70,
    blueLow: 30,
    blueHigh: 80,
    yellowLow: 20,
    yellowHigh: 90,
    orangeLow: 10,
    orangeHigh: 95,
  },
  // 通风率：需要保证足够的新鲜空气
  ventilationRate: {
    normal: 8.0,
    blue: 6.0,
    yellow: 4.0,
    orange: 2.0,
    // 红色预警: < 2.0
  }
}

// 计算预警等级
const getWarningLevel = (data) => {
  const { gasConcentration, temperature, humidity, ventilationRate } = data
  let maxLevel = 0 // 0:正常, 1:蓝色, 2:黄色, 3:橙色, 4:红色

  // 瓦斯浓度检测
  if (gasConcentration >= WARNING_THRESHOLDS.gasConcentration.orange) maxLevel = Math.max(maxLevel, 4)
  else if (gasConcentration >= WARNING_THRESHOLDS.gasConcentration.yellow) maxLevel = Math.max(maxLevel, 3)
  else if (gasConcentration >= WARNING_THRESHOLDS.gasConcentration.blue) maxLevel = Math.max(maxLevel, 2)
  else if (gasConcentration >= WARNING_THRESHOLDS.gasConcentration.normal) maxLevel = Math.max(maxLevel, 1)

  // 温度检测
  if (temperature >= WARNING_THRESHOLDS.temperature.orange) maxLevel = Math.max(maxLevel, 4)
  else if (temperature >= WARNING_THRESHOLDS.temperature.yellow) maxLevel = Math.max(maxLevel, 3)
  else if (temperature >= WARNING_THRESHOLDS.temperature.blue) maxLevel = Math.max(maxLevel, 2)
  else if (temperature >= WARNING_THRESHOLDS.temperature.normal) maxLevel = Math.max(maxLevel, 1)

  // 湿度检测
  if (humidity < WARNING_THRESHOLDS.humidity.orangeLow || humidity > WARNING_THRESHOLDS.humidity.orangeHigh) maxLevel = Math.max(maxLevel, 3)
  else if (humidity < WARNING_THRESHOLDS.humidity.yellowLow || humidity > WARNING_THRESHOLDS.humidity.yellowHigh) maxLevel = Math.max(maxLevel, 2)
  else if (humidity < WARNING_THRESHOLDS.humidity.blueLow || humidity > WARNING_THRESHOLDS.humidity.blueHigh) maxLevel = Math.max(maxLevel, 1)

  // 通风率检测
  if (ventilationRate < WARNING_THRESHOLDS.ventilationRate.orange) maxLevel = Math.max(maxLevel, 4)
  else if (ventilationRate < WARNING_THRESHOLDS.ventilationRate.yellow) maxLevel = Math.max(maxLevel, 3)
  else if (ventilationRate < WARNING_THRESHOLDS.ventilationRate.blue) maxLevel = Math.max(maxLevel, 2)
  else if (ventilationRate < WARNING_THRESHOLDS.ventilationRate.normal) maxLevel = Math.max(maxLevel, 1)

  return maxLevel
}

const WARNING_LABELS = ['正常', '蓝色预警', '黄色预警', '橙色预警', '红色预警']
const WARNING_TYPES = ['', 'info', 'warning', 'warning', 'danger']

// 格式化日期时间
const formatDateTime = (dateStr: string | Date | null | undefined) => {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  if (isNaN(d.getTime())) return String(dateStr)
  return d.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false
  })
}

const monitoringData = ref<any[]>([])
const coalMines = ref<any[]>([])
const query = ref<{ startDate: string; endDate: string; isNormal: boolean | undefined; warningLevel: number | undefined; coalMineId: number | undefined }>({ startDate: '', endDate: '', isNormal: undefined, warningLevel: undefined, coalMineId: undefined })
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const showModal = ref(false)
const isEditing = ref(false)
const showDetail = ref(false)
const detailData = ref<any>(null)
const formData = ref<any>({
  id: null,
  coalMineId: undefined,
  monitoringDate: '',
  gasConcentration: 0,
  temperature: 0,
  humidity: 0,
  pressure: 0,
  ventilationRate: 0,
  isNormal: true,
  notes: ''
})

const mockMonitoringData = [
  {
    id: 1,
    monitoringDate: '2024-01-20T10:00:00',
    gasConcentration: 0.5,
    temperature: 25.5,
    humidity: 60,
    pressure: 0.1,
    ventilationRate: 10,
    isNormal: true,
    notes: ''
  },
  {
    id: 2,
    monitoringDate: '2024-01-20T11:00:00',
    gasConcentration: 0.8,
    temperature: 26.0,
    humidity: 58,
    pressure: 0.11,
    ventilationRate: 9.5,
    isNormal: true,
    notes: ''
  },
  {
    id: 3,
    monitoringDate: '2024-01-20T10:30:00',
    gasConcentration: 1.2,
    temperature: 27.0,
    humidity: 55,
    pressure: 0.12,
    ventilationRate: 8.0,
    isNormal: false,
    notes: '瓦斯浓度偏高'
  },
  {
    id: 4,
    monitoringDate: '2024-01-21T09:00:00',
    gasConcentration: 0.75,
    temperature: 32.0,
    humidity: 65,
    pressure: 0.1,
    ventilationRate: 9.0,
    isNormal: true,
    notes: ''
  },
  {
    id: 5,
    monitoringDate: '2024-01-21T14:00:00',
    gasConcentration: 1.3,
    temperature: 38.0,
    humidity: 72,
    pressure: 0.15,
    ventilationRate: 5.5,
    isNormal: false,
    notes: '需加强通风'
  },
  {
    id: 6,
    monitoringDate: '2024-01-22T08:00:00',
    gasConcentration: 1.8,
    temperature: 42.0,
    humidity: 85,
    pressure: 0.18,
    ventilationRate: 3.2,
    isNormal: false,
    notes: '紧急预警'
  },
  {
    id: 7,
    monitoringDate: '2024-01-22T16:00:00',
    gasConcentration: 2.5,
    temperature: 48.0,
    humidity: 92,
    pressure: 0.22,
    ventilationRate: 1.5,
    isNormal: false,
    notes: '极度危险'
  },
  {
    id: 8,
    monitoringDate: '2024-01-23T10:00:00',
    gasConcentration: 0.4,
    temperature: 52.0,
    humidity: 55,
    pressure: 0.12,
    ventilationRate: 9.0,
    isNormal: false,
    notes: '温度过高'
  },
  {
    id: 9,
    monitoringDate: '2024-01-23T15:00:00',
    gasConcentration: 0.6,
    temperature: 30.0,
    humidity: 45,
    pressure: 0.11,
    ventilationRate: 1.8,
    isNormal: false,
    notes: '通风严重不足'
  },
  {
    id: 10,
    monitoringDate: '2024-01-24T08:30:00',
    gasConcentration: 0.3,
    temperature: 28.0,
    humidity: 8,
    pressure: 0.09,
    ventilationRate: 10.0,
    isNormal: false,
    notes: '湿度过低'
  }
]

const filteredMonitoringData = computed(() => monitoringData.value.filter((i) => {
  const dateOk = !query.value.startDate && !query.value.endDate ||
                 (!query.value.startDate || i.monitoringDate >= query.value.startDate) &&
                 (!query.value.endDate || i.monitoringDate <= query.value.endDate)
  const statusOk = query.value.isNormal === undefined ? true : i.isNormal === query.value.isNormal
  const warningLevelOk = query.value.warningLevel === undefined ? true : getWarningLevel(i) === query.value.warningLevel
  return dateOk && statusOk && warningLevelOk
}))
const pagedMonitoringData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return monitoringData.value.slice(start, start + pageSize.value)
})

const loadData = async () => {
  loading.value = true
  try {
    if (query.value.coalMineId) {
      const res = await getMonitoringDataByCoalMine(query.value.coalMineId, currentPage.value, pageSize.value)
      console.log('API响应:', res)
      monitoringData.value = res.data?.records || res.data || []
      total.value = res.data?.total || monitoringData.value.length
    } else {
      const res = await getAllMonitoringData()
      console.log('API响应:', res)
      monitoringData.value = res.data || []
      total.value = res.data?.length || 0
    }
  } catch (e) {
    console.error('加载监测数据失败:', e)
  } finally {
    loading.value = false
  }
}

const loadCoalMines = async () => {
  try {
    const res = await getAllCoalMines()
    if (res.code === 200) {
      coalMines.value = res.data || []
    }
  } catch (e) {
    console.error('加载煤矿列表失败:', e)
  }
}

const getCoalMineName = (coalMineId: number) => {
  const mine = coalMines.value.find(m => m.id === coalMineId)
  return mine?.name || '-'
}

const openDetailModal = (row: any) => {
  detailData.value = row
  showDetail.value = true
}

const handleDelete = async (id: number) => {
  ElMessageBox.confirm('确认删除该监测记录？', '提示', { type: 'warning' }).then(async () => {
    try {
      await deleteMonitoringDataApi(id)
      ElMessage.success('删除成功')
      loadData()
    } catch (e: any) {
      ElMessage.error(e.message || '删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  loadCoalMines()
  loadData()
})

const resetQuery = () => {
  query.value = { startDate: '', endDate: '', isNormal: undefined, warningLevel: undefined, coalMineId: undefined }
  currentPage.value = 1
  loadData()
}

const getIndex = (index) => (currentPage.value - 1) * pageSize.value + index + 1

const openAddModal = () => {
  isEditing.value = false
  formData.value = {
    id: null,
    coalMineId: query.value.coalMineId || (coalMines.value.length > 0 ? coalMines.value[0].id : undefined),
    monitoringDate: new Date().toISOString().slice(0, 16).replace('T', ' '),
    gasConcentration: 0,
    temperature: 0,
    humidity: 0,
    pressure: 0,
    ventilationRate: 0,
    isNormal: true,
    notes: ''
  }
  showModal.value = true
}

const openEditModal = (data) => {
  isEditing.value = true
  formData.value = { ...data }
  showModal.value = true
}

const saveMonitoringData = async () => {
  if (!formData.value.coalMineId) {
    ElMessage.warning('请选择煤矿')
    return
  }
  if (!formData.value.monitoringDate) {
    ElMessage.warning('请填写监测日期')
    return
  }
  try {
    if (isEditing.value) {
      await updateMonitoringData(formData.value.id, formData.value)
      ElMessage.success('编辑成功')
    } else {
      await createMonitoringData(formData.value)
      ElMessage.success('新增成功')
    }
    showModal.value = false
    loadData()
  } catch (e: any) {
    ElMessage.error(e.message || '操作失败')
  }
}

// ==================== 数据导入 ====================
const showImport = ref(false)
const importCoalMineId = ref(1)
const importing = ref(false)
const importFile = ref<File | null>(null)
const importResult = ref<any>(null)

const openImportDialog = () => {
  importResult.value = null
  importFile.value = null
  showImport.value = true
}

const handleFileChange = (file: any) => {
  importFile.value = file.raw || file
}

const handleFileRemove = () => {
  importFile.value = null
}

const handleImport = async () => {
  if (!importFile.value) {
    ElMessage.warning('请选择CSV文件')
    return
  }
  if (!importCoalMineId.value) {
    ElMessage.warning('请选择目标煤矿')
    return
  }
  importing.value = true
  try {
    const formData = new FormData()
    formData.append('file', importFile.value)
    formData.append('coalMineId', String(importCoalMineId.value))
    const res = await importCsvData(formData)
    importResult.value = res.data || res
    if (!importResult.value.errorMessage) {
      ElMessage.success(`导入成功：${importResult.value.successCount || 0} 条`)
      loadData()
    }
  } catch (e: any) {
    ElMessage.error('导入失败: ' + (e.message || '未知错误'))
  } finally {
    importing.value = false
  }
}

// ==================== 模型训练 ====================
const training = ref(false)

const handleTrainModel = async () => {
  training.value = true
  try {
    const res = await trainModel()
    ElMessage.success(res.message || '模型训练完成')
  } catch (e: any) {
    ElMessage.error('训练失败: ' + (e.message || '请先导入足够的数据(至少50条)'))
  } finally {
    training.value = false
  }
}

const deleteMonitoringData = (id) => {
  ElMessageBox.confirm('确认删除该监测记录？', '提示', { type: 'warning' }).then(async () => {
    try {
      await deleteMonitoringData(id)
      ElMessage.success('删除成功')
      loadData()
    } catch (e: any) {
      ElMessage.error(e.message || '删除失败')
    }
  }).catch(() => {})
}
</script>

<style scoped>
.detail-content {
  max-height: 500px;
  overflow-y: auto;
}
</style>
