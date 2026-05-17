<template>
  <div class="page-wrap">
    <div class="page-header">
      <div>
        <h2 class="page-title">事故信息管理</h2>
        <p class="page-subtitle">记录事故全流程信息并进行状态跟踪</p>
      </div>
      <el-button type="primary" class="primary-btn" @click="openAddModal">新增事故</el-button>
    </div>

    <el-card class="table-card" shadow="never">
      <div class="mb-4 flex gap-3 flex-wrap">
        <el-input v-model="query.keyword" placeholder="按事故类型搜索" clearable style="width: 160px" />
        <el-date-picker
          v-model="query.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          clearable
          style="width: 240px"
        />
        <el-select v-model="query.accidentType" clearable placeholder="事故类型" style="width: 140px">
          <el-option label="瓦斯爆炸" value="瓦斯爆炸" />
          <el-option label="顶板坍塌" value="顶板坍塌" />
          <el-option label="透水事故" value="透水事故" />
          <el-option label="火灾事故" value="火灾事故" />
          <el-option label="机电事故" value="机电事故" />
        </el-select>
        <el-select v-model="query.severity" clearable placeholder="严重程度" style="width: 120px">
          <el-option label="轻微" value="轻微" />
          <el-option label="中度" value="中度" />
          <el-option label="严重" value="严重" />
          <el-option label="特别严重" value="特别严重" />
        </el-select>
        <el-select v-model="query.status" clearable placeholder="状态" style="width: 120px">
          <el-option label="未处理" value="未处理" />
          <el-option label="处理中" value="处理中" />
          <el-option label="已处理" value="已处理" />
        </el-select>
        <el-button type="primary" @click="currentPage = 1">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>

      <el-table :data="pagedAccidents" stripe>
        <el-table-column label="序号" width="70" type="index" :index="getIndex" />
        <el-table-column prop="accidentDate" label="事故日期" min-width="120" />
        <el-table-column prop="accidentType" label="事故类型" min-width="120" />
        <el-table-column prop="severity" label="严重程度" min-width="100" />
        <el-table-column label="伤亡情况" min-width="120">
          <template #default="{ row }">{{ row.casualties }}死 {{ row.injuries }}伤</template>
        </el-table-column>
        <el-table-column label="经济损失" min-width="110">
          <template #default="{ row }">{{ row.economicLoss }}万元</template>
        </el-table-column>
        <el-table-column label="煤矿" min-width="120">
          <template #default="{ row }">{{ getCoalMineName(row.coalMineId) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === '已处理' ? 'success' : row.status === '处理中' ? 'warning' : 'danger'" effect="light">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEditModal(row)">编辑</el-button>
            <el-button link type="danger" @click="deleteAccident(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="mt-4 flex justify-end">
        <el-pagination
          :current-page="currentPage"
          :page-size="pageSize"
          :total="filteredAccidents.length"
          :page-sizes="[5, 10, 20]"
          layout="total, sizes, prev, pager, next"
          @current-change="(v) => currentPage = v"
          @size-change="(v) => pageSize = v"
        />
      </div>
    </el-card>

    <el-dialog v-model="showModal" :title="isEditing ? '编辑事故' : '新增事故'" width="760px" destroy-on-close>
      <el-form :model="formData" label-width="100px">
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="事故日期" required><el-date-picker v-model="formData.accidentDate" type="date" value-format="YYYY-MM-DD" class="w-full" /></el-form-item>
          <el-form-item label="事故类型" required><el-input v-model="formData.accidentType" /></el-form-item>
          <el-form-item label="严重程度">
            <el-select v-model="formData.severity" class="w-full">
              <el-option label="轻微" value="轻微" />
              <el-option label="中度" value="中度" />
              <el-option label="严重" value="严重" />
              <el-option label="特别严重" value="特别严重" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="formData.status" class="w-full">
              <el-option label="未处理" value="未处理" />
              <el-option label="处理中" value="处理中" />
              <el-option label="已处理" value="已处理" />
            </el-select>
          </el-form-item>
          <el-form-item label="死亡人数"><el-input-number v-model="formData.casualties" :min="0" class="w-full" /></el-form-item>
          <el-form-item label="受伤人数"><el-input-number v-model="formData.injuries" :min="0" class="w-full" /></el-form-item>
          <el-form-item label="经济损失"><el-input-number v-model="formData.economicLoss" :min="0" class="w-full" /></el-form-item>
          <el-form-item label="煤矿">
            <el-select v-model="formData.coalMineId" class="w-full">
              <el-option v-for="mine in coalMines" :key="mine.id" :label="mine.name" :value="mine.id" />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="事故描述"><el-input v-model="formData.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showModal = false">取消</el-button>
        <el-button type="primary" @click="saveAccident">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllAccidents, createAccident, updateAccident, deleteAccident as deleteAccidentApi, getAllCoalMines } from '../api'

const accidents = ref([])
const query = ref({ keyword: '', dateRange: [], accidentType: '', severity: '', status: '' })
const currentPage = ref(1)
const pageSize = ref(10)
const coalMines = ref([])
const showModal = ref(false)
const isEditing = ref(false)
const loading = ref(false)
const formData = ref({
  id: null,
  accidentDate: '',
  accidentType: '',
  severity: '',
  description: '',
  casualties: 0,
  injuries: 0,
  economicLoss: 0,
  status: '未处理',
  coalMineId: null
})

const filteredAccidents = computed(() => accidents.value.filter((a) => {
  const keywordOk = !query.value.keyword || (a.accidentType || '').includes(query.value.keyword)
  const dateOk = !query.value.dateRange || query.value.dateRange.length === 0 ||
                 (!query.value.dateRange[0] || a.accidentDate >= query.value.dateRange[0]) &&
                 (!query.value.dateRange[1] || a.accidentDate <= query.value.dateRange[1])
  const typeOk = !query.value.accidentType || a.accidentType === query.value.accidentType
  const severityOk = !query.value.severity || a.severity === query.value.severity
  const statusOk = !query.value.status || a.status === query.value.status
  return keywordOk && dateOk && typeOk && severityOk && statusOk
}))
const pagedAccidents = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredAccidents.value.slice(start, start + pageSize.value)
})

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const [accidentsRes, coalMinesRes] = await Promise.all([
      getAllAccidents(),
      getAllCoalMines()
    ])
    accidents.value = accidentsRes.data || []
    coalMines.value = coalMinesRes.data || []
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})

const resetQuery = () => {
  query.value = { keyword: '', dateRange: [], accidentType: '', severity: '', status: '' }
  currentPage.value = 1
}

const getIndex = (index) => (currentPage.value - 1) * pageSize.value + index + 1

// 获取煤矿名称
const getCoalMineName = (coalMineId) => {
  if (!coalMineId) return '未知'
  const mine = coalMines.value.find(m => m.id === coalMineId)
  return mine?.name || '未知'
}

const openAddModal = () => {
  isEditing.value = false
  formData.value = {
    id: null,
    accidentDate: '',
    accidentType: '',
    severity: '',
    description: '',
    casualties: 0,
    injuries: 0,
    economicLoss: 0,
    status: '未处理',
    coalMineId: null
  }
  showModal.value = true
}

const openEditModal = (accident) => {
  isEditing.value = true
  formData.value = {
    ...accident,
    coalMineId: accident.coalMineId || accident.coalMine?.id || null
  }
  showModal.value = true
}

const saveAccident = async () => {
  if (!formData.value.accidentType || !formData.value.accidentDate) {
    ElMessage.warning('请填写事故日期和事故类型')
    return
  }
  try {
    if (isEditing.value) {
      await updateAccident(formData.value.id, formData.value)
    } else {
      await createAccident(formData.value)
    }
    showModal.value = false
    ElMessage.success(isEditing.value ? '编辑成功' : '新增成功')
    loadData()
  } catch (error) {
    console.error('保存失败:', error)
  }
}

const deleteAccident = (id) => {
  ElMessageBox.confirm('确认删除该事故记录？', '提示', { type: 'warning' }).then(async () => {
    try {
      await deleteAccidentApi(id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}
</script>