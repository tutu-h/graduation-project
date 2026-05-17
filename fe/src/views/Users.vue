<template>
  <div class="page-wrap">
    <div class="page-header">
      <div>
        <h2 class="page-title">用户管理</h2>
        <p class="page-subtitle">支持查询筛选、分页展示和用户维护</p>
      </div>
      <el-button type="primary" class="primary-btn" @click="openAdd">新增用户</el-button>
    </div>

    <el-card class="table-card" shadow="never">
      <div class="mb-4 flex gap-3">
        <el-input v-model="query.keyword" placeholder="按用户名/姓名搜索" clearable />
        <el-select v-model="query.role" clearable placeholder="角色" style="width: 140px">
          <el-option label="admin" value="admin" />
          <el-option label="user" value="user" />
        </el-select>
        <el-button type="primary" @click="currentPage = 1">查询</el-button>
        <el-button @click="resetQuery">重置</el-button>
      </div>

      <el-table :data="pagedUsers" stripe>
        <el-table-column label="序号" width="70" type="index" :index="getIndex" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="realName" label="姓名" min-width="120" />
        <el-table-column prop="role" label="角色" width="100" />
        <el-table-column prop="phone" label="电话" min-width="130" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><el-tag :type="String(row.status) === '1' ? 'success' : 'info'">{{ String(row.status) === '1' ? '启用' : '禁用' }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="removeUser(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-4 flex justify-end">
        <el-pagination
          :current-page="currentPage"
          :page-size="pageSize"
          :total="filteredUsers.length"
          :page-sizes="[5, 10, 20]"
          layout="total, sizes, prev, pager, next"
          @current-change="(v) => currentPage = v"
          @size-change="(v) => pageSize = v"
        />
      </div>
    </el-card>

    <el-dialog v-model="showDialog" :title="isEditing ? '编辑用户' : '新增用户'" width="620px">
      <el-form :model="formData" label-width="90px">
        <el-form-item label="用户名"><el-input v-model="formData.username" :disabled="isEditing" /></el-form-item>
        <el-form-item label="真实姓名"><el-input v-model="formData.realName" /></el-form-item>
        <el-form-item v-if="!isEditing" label="密码"><el-input v-model="formData.password" type="password" show-password /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="formData.role" class="w-full">
            <el-option label="admin" value="admin" />
            <el-option label="user" value="user" />
          </el-select>
        </el-form-item>
        <el-form-item label="电话"><el-input v-model="formData.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="formData.email" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="formData.status" class="w-full">
            <el-option label="启用" value="1" />
            <el-option label="禁用" value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveUser">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteUser, getAllUsers, register, updateUser } from '../api'

const users = ref<any[]>([])
const query = ref({ keyword: '', role: '' })
const currentPage = ref(1)
const pageSize = ref(10)
const showDialog = ref(false)
const isEditing = ref(false)
const formData = ref<any>({})

const filteredUsers = computed(() => users.value.filter(u => {
  const keywordOk = !query.value.keyword || `${u.username || ''}${u.realName || ''}`.includes(query.value.keyword)
  const roleOk = !query.value.role || u.role === query.value.role
  return keywordOk && roleOk
}))

const pagedUsers = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredUsers.value.slice(start, start + pageSize.value)
})

const loadUsers = async () => {
  try {
    const res = await getAllUsers()
    users.value = res.data || []
  } catch (e: any) {
    ElMessage.error(e?.message || '获取用户列表失败')
    users.value = []
  }
}

const resetQuery = () => {
  query.value = { keyword: '', role: '' }
  currentPage.value = 1
}

const getIndex = (index) => (currentPage.value - 1) * pageSize.value + index + 1

const openAdd = () => {
  isEditing.value = false
  formData.value = { username: '', password: '', realName: '', role: 'user', phone: '', email: '', status: '1' }
  showDialog.value = true
}

const openEdit = (row) => {
  isEditing.value = true
  formData.value = { ...row, status: String(row.status ?? '1') }
  showDialog.value = true
}

const saveUser = async () => {
  if (!formData.value.username) return ElMessage.warning('请输入用户名')
  if (!isEditing.value && !formData.value.password) return ElMessage.warning('请输入密码')

  try {
    if (isEditing.value) {
      await updateUser(formData.value.id, formData.value)
      ElMessage.success('编辑成功')
    } else {
      await register(formData.value)
      ElMessage.success('新增成功')
    }
    showDialog.value = false
    await loadUsers()
  } catch (e: any) {
    ElMessage.error(e?.message || '保存失败')
  }
}

const removeUser = async (id: number) => {
  try {
    await ElMessageBox.confirm('确认删除该用户？', '提示', { type: 'warning' })
    await deleteUser(id)
    ElMessage.success('删除成功')
    await loadUsers()
  } catch (e: any) {
    if (e?.message) ElMessage.error(e.message)
  }
}

onMounted(loadUsers)
</script>

