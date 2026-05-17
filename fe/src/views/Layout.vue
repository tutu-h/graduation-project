<template>
  <div class="flex min-h-screen">
    <!-- 侧边栏 -->
    <div class="w-64 bg-[#1a1a2e] text-white flex-shrink-0 shadow-lg">
      <div class="p-5 border-b border-gray-700">
        <div class="flex items-center gap-3">
          <div class="w-10 h-10 rounded-lg bg-gradient-to-br from-amber-400 to-orange-500 flex items-center justify-center text-xl">
            ⛏
          </div>
          <div>
            <h1 class="text-base font-bold">煤矿事故管理系统</h1>
            <p class="text-xs text-gray-400">Coal Mine Safety System</p>
          </div>
        </div>
      </div>
      <nav class="mt-4 px-3">
        <div class="text-xs text-gray-500 uppercase tracking-wider px-3 mb-2">主菜单</div>
        <router-link v-for="item in menuItems" :key="item.path"
          :to="item.path"
          class="flex items-center gap-3 px-3 py-2.5 rounded-lg mb-1 transition-all duration-200"
          :class="$route.path === item.path ? 'bg-blue-600 text-white shadow-md' : 'text-gray-300 hover:bg-white/10 hover:text-white'">
          <el-icon :size="18"><component :is="item.icon" /></el-icon>
          <span class="text-sm">{{ item.label }}</span>
        </router-link>
        <div class="text-xs text-gray-500 uppercase tracking-wider px-3 mb-2 mt-6">系统管理</div>
        <router-link to="/app/users"
          class="flex items-center gap-3 px-3 py-2.5 rounded-lg mb-1 transition-all duration-200"
          :class="$route.path === '/app/users' ? 'bg-blue-600 text-white shadow-md' : 'text-gray-300 hover:bg-white/10 hover:text-white'">
          <el-icon :size="18"><UserFilled /></el-icon>
          <span class="text-sm">用户管理</span>
        </router-link>
      </nav>
    </div>

    <!-- 主内容区 -->
    <div class="flex-1 flex flex-col overflow-hidden">
      <!-- 顶部栏 -->
      <header class="h-14 bg-white shadow-sm flex items-center justify-between px-6 flex-shrink-0">
        <div class="flex items-center gap-2 text-gray-600">
          <el-icon :size="16"><Location /></el-icon>
          <span class="text-sm font-medium">{{ $route.meta.title || '首页' }}</span>
        </div>
        <div class="flex items-center gap-4">
          <span class="text-sm text-gray-500">欢迎，{{ userName }}</span>
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="flex items-center gap-2 cursor-pointer hover:text-blue-600">
              <div class="w-8 h-8 rounded-full bg-gradient-to-br from-blue-400 to-blue-600 flex items-center justify-center text-white text-xs font-bold">
                {{ userName?.charAt(0) }}
              </div>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- 页面内容 -->
      <main class="flex-1 overflow-auto p-6 bg-gray-50">
        <router-view v-slot="{ Component }">
          <keep-alive include="RealtimeOverview,RealtimeMonitoring">
            <component :is="Component" />
          </keep-alive>
        </router-view>
      </main>
    </div>

    <!-- 左下角危险预警按钮（全局） -->
    <div class="fixed left-4 bottom-4 z-50">
      <el-badge :value="dangerMessages.length" :hidden="dangerMessages.length === 0" :max="99">
        <el-button type="danger" size="large" circle @click="showDangerPanel = true">
          <el-icon :size="24"><WarningFilled /></el-icon>
        </el-button>
      </el-badge>
    </div>

    <!-- 左下角危险预警抽屉（全局） -->
    <el-drawer
      v-model="showDangerPanel"
      title="危险预警记录"
      direction="ltr"
      size="380px"
      @open="showDangerPopup = false"
    >
      <div class="warning-panel">
        <div class="warning-panel-header danger-header">
          <span>共 {{ dangerMessages.length }} 条危险预警</span>
          <el-button size="small" type="danger" plain @click="clearDangerMessages">清空全部</el-button>
        </div>
        
        <el-scrollbar height="calc(100vh - 180px)">
          <div v-if="dangerMessages.length === 0" class="no-warnings">
            <el-icon :size="48" color="#dc2626"><WarningFilled /></el-icon>
            <p>暂无危险预警</p>
          </div>
          
          <div
            v-for="(msg, index) in dangerMessages"
            :key="index"
            class="warning-item danger"
            @click="goToDetail(msg.coalMineId)"
          >
            <div class="warning-item-header">
              <el-tag type="danger" size="small">危险</el-tag>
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

    <!-- 左下角危险预警弹窗（全局） -->
    <transition name="slide-up">
      <div v-if="showDangerPopup && currentDangerMessage" class="danger-toast">
        <div class="toast-header">
          <el-icon :size="20" color="#dc2626"><WarningFilled /></el-icon>
          <span>危险预警</span>
          <el-icon class="close-btn" @click="showDangerPopup = false"><Close /></el-icon>
        </div>
        <div class="toast-body">
          <div class="toast-coalmine">{{ currentDangerMessage.coalMineName }}</div>
          <div class="toast-message">{{ currentDangerMessage.message }}</div>
          <div class="toast-detail">
            <span>异常指数: {{ (currentDangerMessage.anomalyScore * 100).toFixed(1) }}%</span>
            <span>风险等级: {{ currentDangerMessage.riskLevel }}级</span>
          </div>
        </div>
        <div class="toast-footer">
          <el-button size="small" @click="showDangerPopup = false">关闭</el-button>
          <el-button type="danger" size="small" @click="handleViewDangerDetail">查看详情</el-button>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, provide, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import {
  HomeFilled,
  WarnTriangleFilled,
  DataAnalysis,
  User,
  Lock,
  UserFilled,
  Location,
  ArrowDown,
  SwitchButton,
  Monitor,
  OfficeBuilding,
  WarningFilled,
  Close
} from '@element-plus/icons-vue'

const router = useRouter()
const userName = computed(() => {
  const user = localStorage.getItem('user')
  return user ? JSON.parse(user).realName || JSON.parse(user).username : '用户'
})

const menuItems = [
  { path: '/app/home', label: '系统首页', icon: HomeFilled },
  { path: '/app/coalmines', label: '煤矿信息', icon: OfficeBuilding },
  { path: '/app/realtime', label: '实时监测', icon: Monitor },
  { path: '/app/monitoring', label: '监测数据', icon: DataAnalysis },
  { path: '/app/accidents', label: '事故信息', icon: WarnTriangleFilled },
  { path: '/app/safety', label: '安全检查', icon: Lock },
  { path: '/app/personnel', label: '人员管理', icon: User },
  { path: '/app/evaluation', label: '算法评估', icon: DataAnalysis },
]

// ========== 全局危险预警系统 ==========

// 危险预警消息列表
interface DangerMessage {
  coalMineId: number
  coalMineName: string
  level: 'danger' | 'warning'
  message: string
  anomalyScore: number
  riskLevel: number
  timestamp: Date
}

const dangerMessages = ref<DangerMessage[]>([])
const showDangerPanel = ref(false)
const showDangerPopup = ref(false)
const currentDangerMessage = ref<DangerMessage | null>(null)

// 提供给子组件使用
provide('dangerMessages', dangerMessages)

// 格式化时间
const formatTime = (date: Date) => {
  const d = new Date(date)
  return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
}

// 添加危险预警
const addDangerMessage = (warning: Omit<DangerMessage, 'timestamp'>) => {
  const newMsg = {
    ...warning,
    timestamp: new Date()
  }
  dangerMessages.value.unshift(newMsg)
  
  // 如果抽屉已打开，只添加记录不弹窗
  if (showDangerPanel.value) {
    return
  }
  
  // 显示弹窗
  currentDangerMessage.value = newMsg
  showDangerPopup.value = true
  
  // 3秒后自动关闭弹窗
  setTimeout(() => {
    if (showDangerPopup.value && currentDangerMessage.value?.timestamp === newMsg.timestamp) {
      showDangerPopup.value = false
    }
  }, 5000)
  
  // 最多保留100条记录
  if (dangerMessages.value.length > 100) {
    dangerMessages.value = dangerMessages.value.slice(0, 100)
  }
}

// 提供 addDangerMessage 给子组件使用（必须在函数定义之后）
provide('addDangerMessage', addDangerMessage)

// 清空危险预警
const clearDangerMessages = () => {
  dangerMessages.value = []
  ElMessageBox.confirm('已清空全部危险预警', '提示', {
    confirmButtonText: '确定',
    type: 'success'
  })
}

// 查看危险详情
const handleViewDangerDetail = () => {
  if (currentDangerMessage.value) {
    goToDetail(currentDangerMessage.value.coalMineId)
  }
}

// 跳转到详情页
const goToDetail = (coalMineId: number) => {
  showDangerPanel.value = false
  showDangerPopup.value = false
  router.push(`/app/realtime/${coalMineId}`)
}

const handleCommand = (command: string) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      router.push('/login')
    }).catch(() => {})
  }
}
</script>

<style scoped>
/* 左下角危险预警弹窗 */
.danger-toast {
  position: fixed;
  left: 20px;
  bottom: 80px;
  width: 260px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 8px 32px rgba(220, 38, 38, 0.3);
  border: 1px solid #fecaca;
  z-index: 9999;
  overflow: hidden;
}

.toast-header {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  background: #fef2f2;
  border-bottom: 1px solid #fecaca;
  font-weight: 600;
  color: #dc2626;
  font-size: 13px;
}

.toast-header .close-btn {
  margin-left: auto;
  cursor: pointer;
  opacity: 0.6;
  transition: opacity 0.2s;
  font-size: 14px;
}

.toast-header .close-btn:hover {
  opacity: 1;
}

.toast-body {
  padding: 10px 12px;
}

.toast-coalmine {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 6px;
}

.toast-message {
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
  line-height: 1.4;
}

.toast-detail {
  display: flex;
  gap: 10px;
  font-size: 11px;
  color: #999;
}

.toast-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  padding: 8px 12px;
  background: #f9fafb;
  border-top: 1px solid #eee;
}

/* 弹窗动画 */
.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.3s ease;
}

.slide-up-enter-from,
.slide-up-leave-to {
  opacity: 0;
  transform: translateY(20px);
}

/* 危险预警面板样式 */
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

.warning-panel-header.danger-header {
  color: #dc2626;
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
  background: #fef2f2;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 12px;
  border-left: 3px solid #dc2626;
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
