<template>
  <div class="page-wrap">
    <div class="page-header">
      <div>
        <h2 class="page-title">安全检查管理</h2>
        <p class="page-subtitle">支持查询筛选、分页浏览与增删改</p>
      </div>
      <el-button type="primary" class="primary-btn" @click="openAdd">新增检查</el-button>
    </div>

    <el-card class="table-card" shadow="never">
      <div class="mb-4 flex gap-3 flex-wrap">
        <el-input v-model="query.keyword" placeholder="按检查人搜索" clearable style="width: 160px" />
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
        <el-select v-model="query.inspectionType" clearable placeholder="检查类型" style="width: 140px">
          <el-option label="日常检查" value="日常检查" />
          <el-option label="专项检查" value="专项检查" />
          <el-option label="月度检查" value="月度检查" />
          <el-option label="季度检查" value="季度检查" />
          <el-option label="年度检查" value="年度检查" />
        </el-select>
        <el-select v-model="query.result" clearable placeholder="检查结果" style="width: 140px">
          <el-option label="合格" value="合格" />
          <el-option label="待整改" value="待整改" />
          <el-option label="不合格" value="不合格" />
        </el-select>
        <el-select v-model="query.status" clearable placeholder="状态" style="width: 140px">
          <el-option label="已完成" value="已完成" />
          <el-option label="进行中" value="进行中" />
          <el-option label="已归档" value="已归档" />
        </el-select>
        <el-button type="primary" @click="currentPage = 1">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>

      <el-table :data="pagedList" stripe>
        <el-table-column label="序号" width="70" type="index" :index="getIndex" />
        <el-table-column prop="inspectionDate" label="检查日期" min-width="120" />
        <el-table-column prop="inspector" label="检查人" min-width="100" />
        <el-table-column prop="inspectionType" label="检查类型" min-width="120" />
        <el-table-column prop="hazardCount" label="隐患数" width="90" />
        <el-table-column label="检查结果" width="110">
          <template #default="{ row }">
            <el-tag :type="row.result === '合格' ? 'success' : row.result === '待整改' ? 'warning' : 'danger'">{{ row.result }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-4 flex justify-end">
        <el-pagination
          :current-page="currentPage"
          :page-size="pageSize"
          :total="filteredList.length"
          :page-sizes="[5, 10, 20]"
          layout="total, sizes, prev, pager, next"
          @current-change="(v) => currentPage = v"
          @size-change="(v) => pageSize = v"
        />
      </div>
    </el-card>

    <el-dialog v-model="showDialog" :title="isEditing ? '编辑检查' : '新增检查'" width="640px">
      <el-form :model="formData" label-width="100px">
        <el-form-item label="检查日期"><el-input v-model="formData.inspectionDate" /></el-form-item>
        <el-form-item label="检查人"><el-input v-model="formData.inspector" /></el-form-item>
        <el-form-item label="检查类型"><el-input v-model="formData.inspectionType" /></el-form-item>
        <el-form-item label="隐患数"><el-input-number v-model="formData.hazardCount" :min="0" class="w-full" /></el-form-item>
        <el-form-item label="检查结果">
          <el-select v-model="formData.result" class="w-full">
            <el-option label="合格" value="合格" />
            <el-option label="待整改" value="待整改" />
            <el-option label="不合格" value="不合格" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态"><el-input v-model="formData.status" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createSafetyInspection, deleteSafetyInspection, getAllSafetyInspections, updateSafetyInspection } from '../api'

const list = ref<any[]>([])
const query = ref({ keyword: '', dateRange: [], inspectionType: '', result: '', status: '' })
const currentPage = ref(1)
const pageSize = ref(10)
const showDialog = ref(false)
const isEditing = ref(false)
const formData = ref<any>({})

const filteredList = computed(() => list.value.filter(item => {
  const keywordOk = !query.value.keyword || (item.inspector || '').includes(query.value.keyword)
  const dateOk = !query.value.dateRange || query.value.dateRange.length === 0 ||
                 (!query.value.dateRange[0] || item.inspectionDate >= query.value.dateRange[0]) &&
                 (!query.value.dateRange[1] || item.inspectionDate <= query.value.dateRange[1])
  const typeOk = !query.value.inspectionType || item.inspectionType === query.value.inspectionType
  const resultOk = !query.value.result || item.result === query.value.result
  const statusOk = !query.value.status || item.status === query.value.status
  return keywordOk && dateOk && typeOk && resultOk && statusOk
}))

const pagedList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredList.value.slice(start, start + pageSize.value)
})

const resetQuery = () => {
  query.value = { keyword: '', dateRange: [], inspectionType: '', result: '', status: '' }
  currentPage.value = 1
}

const getIndex = (index) => (currentPage.value - 1) * pageSize.value + index + 1

const loadData = async () => {
  try {
    const res = await getAllSafetyInspections()
    list.value = res.data || []
  } catch (e: any) {
    ElMessage.error(e?.message || '获取安全检查数据失败')
    list.value = []
  }
}

const openAdd = () => {
  isEditing.value = false
  formData.value = { inspectionDate: '', inspector: '', inspectionType: '', hazardCount: 0, result: '合格', status: '已完成' }
  showDialog.value = true
}

const openEdit = (row) => {
  isEditing.value = true
  formData.value = { ...row }
  showDialog.value = true
}

const save = async () => {
  try {
    if (isEditing.value) {
      await updateSafetyInspection(formData.value.id, formData.value)
      ElMessage.success('编辑成功')
    } else {
      await createSafetyInspection(formData.value)
      ElMessage.success('新增成功')
    }
    showDialog.value = false
    await loadData()
  } catch (e: any) {
    ElMessage.error(e?.message || '保存失败')
  }
}

const remove = async (id: number) => {
  try {
    await ElMessageBox.confirm('确认删除该记录？', '提示', { type: 'warning' })
    await deleteSafetyInspection(id)
    ElMessage.success('删除成功')
    await loadData()
  } catch (e: any) {
    // 取消删除也会走这里，不必强提示
    if (e?.message) ElMessage.error(e.message)
  }
}

onMounted(loadData)
</script>

