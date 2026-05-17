<template>
  <div class="min-h-screen bg-gradient-to-br from-slate-900 via-blue-950 to-slate-900 flex items-center justify-center p-4">
    <div class="absolute inset-0 overflow-hidden">
      <div class="absolute w-96 h-96 bg-amber-500/10 rounded-full -top-48 -left-48 blur-3xl"></div>
      <div class="absolute w-96 h-96 bg-blue-500/10 rounded-full -bottom-48 -right-48 blur-3xl"></div>
    </div>

    <div class="relative w-full max-w-md">
      <div class="text-center mb-8">
        <div class="inline-flex items-center justify-center w-16 h-16 rounded-2xl bg-gradient-to-br from-amber-400 to-orange-500 mb-4 text-3xl shadow-lg shadow-orange-500/25">
          ⛏
        </div>
        <h1 class="text-2xl font-bold text-white">煤矿事故管理系统</h1>
        <p class="text-gray-400 text-sm mt-1">Coal Mine Accident Management System</p>
      </div>

      <div class="bg-white/10 backdrop-blur-xl rounded-2xl p-8 shadow-2xl border border-white/10">
        <div class="flex mb-6 bg-white/5 rounded-lg p-1">
          <button @click="activeTab = 'login'"
            class="flex-1 py-2 text-sm rounded-md transition-all"
            :class="activeTab === 'login' ? 'bg-white text-gray-900 shadow font-medium' : 'text-gray-300 hover:text-white'">
            登录
          </button>
          <button @click="activeTab = 'register'"
            class="flex-1 py-2 text-sm rounded-md transition-all"
            :class="activeTab === 'register' ? 'bg-white text-gray-900 shadow font-medium' : 'text-gray-300 hover:text-white'">
            注册
          </button>
        </div>

        <!-- 登录表单 -->
        <el-form v-if="activeTab === 'login'" :model="loginForm" @submit.prevent="handleLogin" size="large">
          <div class="mb-4">
            <label class="block text-gray-300 text-sm mb-2">用户名</label>
            <input v-model="loginForm.username" type="text" placeholder="请输入用户名"
              class="w-full px-4 py-3 rounded-lg bg-white/10 border border-white/20 text-white placeholder-gray-400 focus:outline-none focus:border-amber-400 focus:ring-1 focus:ring-amber-400 transition-all">
          </div>
          <div class="mb-6">
            <label class="block text-gray-300 text-sm mb-2">密码</label>
            <input v-model="loginForm.password" type="password" placeholder="请输入密码"
              class="w-full px-4 py-3 rounded-lg bg-white/10 border border-white/20 text-white placeholder-gray-400 focus:outline-none focus:border-amber-400 focus:ring-1 focus:ring-amber-400 transition-all">
          </div>
          <button type="submit" :disabled="loading"
            class="w-full py-3 rounded-lg bg-gradient-to-r from-amber-400 to-orange-500 text-white font-medium hover:from-amber-500 hover:to-orange-600 transition-all shadow-lg shadow-orange-500/25 disabled:opacity-50">
            {{ loading ? '登录中...' : '登 录' }}
          </button>
          <p class="text-center text-gray-500 text-xs mt-4">默认管理员: admin / admin123</p>
        </el-form>

        <!-- 注册表单 -->
        <el-form v-else :model="registerForm" @submit.prevent="handleRegister" size="large">
          <div class="mb-4">
            <label class="block text-gray-300 text-sm mb-2">用户名</label>
            <input v-model="registerForm.username" type="text" placeholder="请输入用户名"
              class="w-full px-4 py-3 rounded-lg bg-white/10 border border-white/20 text-white placeholder-gray-400 focus:outline-none focus:border-amber-400 focus:ring-1 focus:ring-amber-400 transition-all">
          </div>
          <div class="mb-4">
            <label class="block text-gray-300 text-sm mb-2">真实姓名</label>
            <input v-model="registerForm.realName" type="text" placeholder="请输入真实姓名"
              class="w-full px-4 py-3 rounded-lg bg-white/10 border border-white/20 text-white placeholder-gray-400 focus:outline-none focus:border-amber-400 focus:ring-1 focus:ring-amber-400 transition-all">
          </div>
          <div class="mb-4">
            <label class="block text-gray-300 text-sm mb-2">密码</label>
            <input v-model="registerForm.password" type="password" placeholder="请输入密码"
              class="w-full px-4 py-3 rounded-lg bg-white/10 border border-white/20 text-white placeholder-gray-400 focus:outline-none focus:border-amber-400 focus:ring-1 focus:ring-amber-400 transition-all">
            <p v-if="registerForm.password" :class="passwordValid ? 'text-green-400' : 'text-red-400'"
              class="text-xs mt-1">
              {{ passwordValid ? '密码格式正确' : '密码需包含字母和数字，且至少6位' }}
            </p>
          </div>
          <div class="mb-6">
            <label class="block text-gray-300 text-sm mb-2">联系电话</label>
            <div class="flex gap-0">
              <select v-model="phonePrefix"
                class="px-3 py-3 rounded-l-lg bg-white/10 border border-white/20 border-r-0 text-white text-sm focus:outline-none focus:border-amber-400 transition-all cursor-pointer min-w-[80px]">
                <option value="+86" class="bg-slate-800">+86</option>
              </select>
              <input v-model="registerForm.phone" type="text" placeholder="请输入手机号" maxlength="11"
                class="flex-1 px-4 py-3 rounded-r-lg bg-white/10 border border-white/20 text-white placeholder-gray-400 focus:outline-none focus:border-amber-400 focus:ring-1 focus:ring-amber-400 transition-all">
            </div>
            <p v-if="registerForm.phone"
              :class="phoneValid ? 'text-green-400' : 'text-red-400'"
              class="text-xs mt-1">
              {{ phoneValid ? '电话格式正确' : '请输入正确的手机号，例如：13800138000' }}
            </p>
            <p v-else class="text-gray-500 text-xs mt-1">请输入11位手机号码</p>
          </div>
          <button type="submit" :disabled="loading"
            class="w-full py-3 rounded-lg bg-gradient-to-r from-amber-400 to-orange-500 text-white font-medium hover:from-amber-500 hover:to-orange-600 transition-all shadow-lg shadow-orange-500/25 disabled:opacity-50">
            {{ loading ? '注册中...' : '注 册' }}
          </button>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register } from '../api'

const router = useRouter()
const route = useRoute()
const activeTab = ref('login')
const loading = ref(false)

const loginForm = ref({ username: '', password: '' })
const registerForm = ref({ username: '', password: '', realName: '', phone: '' })
const phonePrefix = ref('+86')

const passwordReg = /^(?=.*[A-Za-z])(?=.*\d).{6,}$/
const phoneReg = /^1[3-9]\d{9}$/

const passwordValid = computed(() => passwordReg.test(registerForm.value.password || ''))
const phoneValid = computed(() => phoneReg.test(registerForm.value.phone || ''))

const handleLogin = async () => {
  if (!loginForm.value.username || !loginForm.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const res: any = await login(loginForm.value)
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('user', JSON.stringify(res.data.user))
    ElMessage.success('登录成功')
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/app/home'
    // replace 更稳：避免出现返回又回到登录页的情况
    await router.replace(redirect)
  } catch (e: any) {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  if (!registerForm.value.username || !registerForm.value.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }

  if (!passwordValid.value) {
    ElMessage.warning('密码需包含字母和数字，且至少6位')
    return
  }

  if (!phoneValid.value) {
    ElMessage.warning('请输入正确的手机号')
    return
  }

  loading.value = true
  try {
    await register({
      ...registerForm.value,
      phone: phonePrefix.value + registerForm.value.phone
    })
    ElMessage.success('注册成功，请登录')
    activeTab.value = 'login'
    loginForm.value.username = registerForm.value.username
    loginForm.value.password = ''
  } catch (e: any) {
    // error handled by interceptor
  } finally {
    loading.value = false
  }
}
</script>
