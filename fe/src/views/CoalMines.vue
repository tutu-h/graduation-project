<template>
  <div class="page-wrap">
    <div class="page-header">
      <div>
        <h2 class="page-title">煤矿信息管理</h2>
        <p class="page-subtitle">维护矿井基础档案、联系人与运行状态</p>
      </div>
      <el-button type="primary" class="primary-btn" @click="openAddModal">新增煤矿</el-button>
    </div>

    <el-card class="table-card" shadow="never">
      <div class="mb-4 space-y-3">
        <div class="flex gap-3 flex-wrap items-center">
          <span class="text-sm text-gray-600">煤矿名称/位置：</span>
          <el-input v-model="query.keyword" placeholder="请输入" clearable style="width: 200px" />
          <span class="text-sm text-gray-600">联系电话：</span>
          <el-input v-model="query.contactPhone" placeholder="请输入" clearable style="width: 160px" />
          <span class="text-sm text-gray-600">联系人：</span>
          <el-select v-model="query.contact" clearable placeholder="请选择" style="width: 140px">
            <el-option v-for="c in contactOptions" :key="c" :label="c" :value="c" />
          </el-select>
        </div>
        <div class="flex gap-3 flex-wrap items-center">
          <span class="text-sm text-gray-600">成立日期：</span>
          <el-date-picker
            v-model="query.startDate"
            type="date"
            placeholder="开始日期"
            value-format="YYYY-MM-DD"
            clearable
            style="width: 130px"
          />
          <span class="text-sm text-gray-400">至</span>
          <el-date-picker
            v-model="query.endDate"
            type="date"
            placeholder="结束日期"
            value-format="YYYY-MM-DD"
            clearable
            style="width: 130px"
          />
          <span class="text-sm text-gray-600">产能范围（吨/年）：</span>
          <el-input-number v-model="query.minCapacity" :min="0" placeholder="最小值" style="width: 140px" />
          <span class="text-sm text-gray-400">~</span>
          <el-input-number v-model="query.maxCapacity" :min="0" placeholder="最大值" style="width: 140px" />
        </div>
        <div class="flex gap-3">
          <el-button type="primary" @click="currentPage = 1">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </div>
      </div>

      <el-table :data="pagedCoalMines" stripe>
        <el-table-column label="序号" width="70" type="index" :index="getIndex" />
        <el-table-column prop="name" label="煤矿名称" min-width="180" />
        <el-table-column prop="location" label="位置" min-width="180" />
        <el-table-column prop="capacity" label="产能(吨/年)" min-width="120" />
        <el-table-column prop="establishedDate" label="成立日期" min-width="120" />
        <el-table-column prop="contactPerson" label="联系人" min-width="100" />
        <el-table-column prop="contactPhone" label="联系电话" min-width="130" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEditModal(row)">编辑</el-button>
            <el-button link type="danger" @click="deleteCoalMine(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="mt-4 flex justify-end">
        <el-pagination
          :current-page="currentPage"
          :page-size="pageSize"
          :total="filteredCoalMines.length"
          :page-sizes="[5, 10, 20]"
          layout="total, sizes, prev, pager, next"
          @current-change="(v) => currentPage = v"
          @size-change="(v) => pageSize = v"
        />
      </div>
    </el-card>

    <el-dialog v-model="showModal" :title="isEditing ? '编辑煤矿' : '新增煤矿'" width="560px" destroy-on-close>
      <el-form :model="formData" label-width="90px">
        <el-form-item label="煤矿名称" required><el-input v-model="formData.name" /></el-form-item>
        <el-form-item label="位置"><el-input v-model="formData.location" /></el-form-item>
        <el-form-item label="产能"><el-input-number v-model="formData.capacity" :min="0" class="w-full" /></el-form-item>
        <el-form-item label="成立日期"><el-date-picker v-model="formData.establishedDate" type="date" value-format="YYYY-MM-DD" class="w-full" /></el-form-item>
        <el-form-item label="联系人"><el-input v-model="formData.contactPerson" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="formData.contactPhone" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showModal = false">取消</el-button>
        <el-button type="primary" @click="saveCoalMine">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllCoalMines, createCoalMine, updateCoalMine, deleteCoalMine as deleteCoalMineApi } from '../api'

const coalMines = ref([])
const query = ref({ keyword: '', contact: '', contactPhone: '', minCapacity: null, maxCapacity: null, startDate: '', endDate: '' })
const currentPage = ref(1)
const pageSize = ref(10)
const showModal = ref(false)
const isEditing = ref(false)
const loading = ref(false)
const formData = ref({
  id: null,
  name: '',
  location: '',
  capacity: null,
  establishedDate: '',
  contactPerson: '',
  contactPhone: ''
})

const contactOptions = computed(() => [...new Set(coalMines.value.map((i) => i.contactPerson).filter(Boolean))])
const filteredCoalMines = computed(() => coalMines.value.filter((i) => {
  const keywordOk = !query.value.keyword || `${i.name || ''}${i.location || ''}`.includes(query.value.keyword)
  const contactOk = !query.value.contact || i.contactPerson === query.value.contact
  const phoneOk = !query.value.contactPhone || (i.contactPhone || '').includes(query.value.contactPhone)
  const capacityOk = (query.value.minCapacity === null || (i.capacity || 0) >= query.value.minCapacity) &&
                      (query.value.maxCapacity === null || (i.capacity || 0) <= query.value.maxCapacity)
  const dateOk = (!query.value.startDate || i.establishedDate >= query.value.startDate) &&
                  (!query.value.endDate || i.establishedDate <= query.value.endDate)
  return keywordOk && contactOk && phoneOk && capacityOk && dateOk
}))
const pagedCoalMines = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredCoalMines.value.slice(start, start + pageSize.value)
})

onMounted(async () => {
  loading.value = true
  try {
    const res = await getAllCoalMines()
    coalMines.value = res.data || []
  } catch (e) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
})

const resetQuery = () => {
  query.value = { keyword: '', contact: '', contactPhone: '', minCapacity: null, maxCapacity: null, startDate: '', endDate: '' }
  currentPage.value = 1
}

const getIndex = (index) => (currentPage.value - 1) * pageSize.value + index + 1

const openAddModal = () => {
  isEditing.value = false
  formData.value = { id: null, name: '', location: '', capacity: null, establishedDate: '', contactPerson: '', contactPhone: '' }
  showModal.value = true
}

const openEditModal = (row) => {
  isEditing.value = true
  formData.value = { ...row }
  showModal.value = true
}

const saveCoalMine = async () => {
  if (!formData.value.name) {
    ElMessage.warning('请填写煤矿名称')
    return
  }
  try {
    if (isEditing.value) {
      await updateCoalMine(formData.value.id, formData.value)
      const index = coalMines.value.findIndex((cm) => cm.id === formData.value.id)
      if (index !== -1) coalMines.value[index] = { ...formData.value }
      ElMessage.success('编辑成功')
    } else {
      await createCoalMine(formData.value)
      const newMine = { ...formData.value, id: Date.now() }
      coalMines.value.unshift(newMine)
      ElMessage.success('新增成功')
    }
    showModal.value = false
  } catch (e) {
    ElMessage.error(isEditing.value ? '编辑失败' : '新增失败')
  }
}

const deleteCoalMine = (id) => {
  ElMessageBox.confirm('确认删除该煤矿信息？', '提示', { type: 'warning' }).then(async () => {
    try {
      await deleteCoalMineApi(id)
      coalMines.value = coalMines.value.filter((cm) => cm.id !== id)
      ElMessage.success('删除成功')
    } catch (e) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}
</script>