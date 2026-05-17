<template>
  <div class="page-wrap">
    <div class="page-header">
      <div>
        <h2 class="page-title">人员管理</h2>
        <p class="page-subtitle">统一维护在职与离职人员档案信息</p>
      </div>
      <el-button type="primary" class="primary-btn" @click="openAddModal">新增人员</el-button>
    </div>

    <el-card class="table-card" shadow="never">
      <div class="mb-4 flex gap-3">
        <el-input v-model="query.keyword" placeholder="按姓名/部门搜索" clearable />
        <el-select v-model="query.status" clearable placeholder="状态" style="width: 140px">
          <el-option label="在职" value="在职" />
          <el-option label="离职" value="离职" />
        </el-select>
        <el-button type="primary" @click="currentPage = 1">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>

      <el-table :data="pagedPersonnel" stripe>
        <el-table-column label="序号" width="70" type="index" :index="getIndex" />
        <el-table-column prop="name" label="姓名" min-width="100" />
        <el-table-column prop="idCard" label="身份证号" min-width="180" />
        <el-table-column prop="gender" label="性别" width="80" />
        <el-table-column prop="age" label="年龄" width="80" />
        <el-table-column prop="position" label="职位" min-width="120" />
        <el-table-column prop="department" label="部门" min-width="120" />
        <el-table-column prop="phone" label="联系电话" min-width="130" />
        <el-table-column prop="hireDate" label="入职日期" min-width="110" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }"><el-tag :type="row.status === '在职' ? 'success' : 'info'">{{ row.status }}</el-tag></template>
        </el-table-column>
        <el-table-column label="所属煤矿" min-width="120">
          <template #default="{ row }">{{ row.coalMineName || row.coalMine?.name || '未知' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEditModal(row)">编辑</el-button>
            <el-button link type="danger" @click="deletePersonnel(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="mt-4 flex justify-end">
        <el-pagination
          :current-page="currentPage"
          :page-size="pageSize"
          :total="filteredPersonnel.length"
          :page-sizes="[5, 10, 20]"
          layout="total, sizes, prev, pager, next"
          @current-change="(v) => currentPage = v"
          @size-change="(v) => pageSize = v"
        />
      </div>
    </el-card>

    <el-dialog v-model="showModal" :title="isEditing ? '编辑人员' : '新增人员'" width="760px" destroy-on-close>
      <el-form :model="formData" label-width="90px">
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="姓名" required><el-input v-model="formData.name" /></el-form-item>
          <el-form-item label="身份证号"><el-input v-model="formData.idCard" /></el-form-item>
          <el-form-item label="性别">
            <el-select v-model="formData.gender" class="w-full">
              <el-option label="男" value="男" />
              <el-option label="女" value="女" />
            </el-select>
          </el-form-item>
          <el-form-item label="年龄"><el-input-number v-model="formData.age" :min="18" :max="70" class="w-full" /></el-form-item>
          <el-form-item label="职位"><el-input v-model="formData.position" /></el-form-item>
          <el-form-item label="部门"><el-input v-model="formData.department" /></el-form-item>
          <el-form-item label="联系电话"><el-input v-model="formData.phone" /></el-form-item>
          <el-form-item label="入职日期"><el-date-picker v-model="formData.hireDate" type="date" value-format="YYYY-MM-DD" class="w-full" /></el-form-item>
          <el-form-item label="状态">
            <el-select v-model="formData.status" class="w-full">
              <el-option label="在职" value="在职" />
              <el-option label="离职" value="离职" />
            </el-select>
          </el-form-item>
          <el-form-item label="煤矿">
            <el-select v-model="formData.coalMineId" class="w-full">
              <el-option v-for="mine in coalMines" :key="mine.id" :label="mine.name" :value="mine.id" />
            </el-select>
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="showModal = false">取消</el-button>
        <el-button type="primary" @click="savePersonnel">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAllCoalMines, getAllPersonnel, createPersonnel, updatePersonnel, deletePersonnel as deletePersonnelApi } from '../api'

const personnel = ref([])
const query = ref({ keyword: '', status: '' })
const currentPage = ref(1)
const pageSize = ref(10)
const coalMines = ref([])
const showModal = ref(false)
const isEditing = ref(false)
const loading = ref(false)
const formData = ref({
  id: null,
  name: '',
  idCard: '',
  gender: '',
  age: null,
  position: '',
  department: '',
  phone: '',
  hireDate: '',
  status: '在职',
  coalMineId: null
})

const filteredPersonnel = computed(() => personnel.value.filter((p) => {
  const keywordOk = !query.value.keyword || `${p.name || ''}${p.department || ''}`.includes(query.value.keyword)
  const statusOk = !query.value.status || p.status === query.value.status
  return keywordOk && statusOk
}))
const pagedPersonnel = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredPersonnel.value.slice(start, start + pageSize.value)
})

onMounted(async () => {
  loading.value = true
  try {
    const [minesRes, personnelRes] = await Promise.all([getAllCoalMines(), getAllPersonnel()])
    coalMines.value = minesRes.data || []
    personnel.value = personnelRes.data || []
  } catch (e) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
})

const resetQuery = () => {
  query.value = { keyword: '', status: '' }
  currentPage.value = 1
}

const getIndex = (index) => (currentPage.value - 1) * pageSize.value + index + 1

const openAddModal = () => {
  isEditing.value = false
  formData.value = {
    id: null,
    name: '',
    idCard: '',
    gender: '',
    age: null,
    position: '',
    department: '',
    phone: '',
    hireDate: '',
    status: '在职',
    coalMineId: null
  }
  showModal.value = true
}

const openEditModal = (person) => {
  isEditing.value = true
  formData.value = {
    ...person,
    coalMineId: person.coalMine?.id || null
  }
  showModal.value = true
}

const savePersonnel = async () => {
  if (!formData.value.name) {
    ElMessage.warning('请填写姓名')
    return
  }
  try {
    if (isEditing.value) {
      await updatePersonnel(formData.value.id, formData.value)
      const index = personnel.value.findIndex(p => p.id === formData.value.id)
      if (index !== -1) {
        const updatedPerson = { ...formData.value }
        updatedPerson.coalMine = coalMines.value.find(cm => cm.id === formData.value.coalMineId)
        personnel.value[index] = updatedPerson
      }
      ElMessage.success('编辑成功')
    } else {
      const res = await createPersonnel(formData.value)
      const newPerson = {
        ...formData.value,
        id: res.data?.id || Date.now()
      }
      newPerson.coalMine = coalMines.value.find(cm => cm.id === formData.value.coalMineId)
      personnel.value.unshift(newPerson)
      ElMessage.success('新增成功')
    }
    showModal.value = false
  } catch (e) {
    ElMessage.error(isEditing.value ? '编辑失败' : '新增失败')
  }
}

const deletePersonnel = (id) => {
  ElMessageBox.confirm('确认删除该人员信息？', '提示', { type: 'warning' }).then(async () => {
    try {
      await deletePersonnelApi(id)
      personnel.value = personnel.value.filter(p => p.id !== id)
      ElMessage.success('删除成功')
    } catch (e) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}
</script>