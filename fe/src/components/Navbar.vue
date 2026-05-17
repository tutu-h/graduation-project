<template>
  <nav class="bg-primary text-white shadow-md">
    <div class="container mx-auto px-4 py-3">
      <div class="flex justify-between items-center">
        <div class="text-xl font-bold">煤矿事故管理系统</div>
        <div class="space-x-4">
          <router-link to="/app/home" class="hover:bg-blue-700 px-3 py-2 rounded-md">首页</router-link>
          <router-link to="/app/coalmines" class="hover:bg-blue-700 px-3 py-2 rounded-md">煤矿信息</router-link>
          <router-link to="/app/accidents" class="hover:bg-blue-700 px-3 py-2 rounded-md">事故信息</router-link>
          <router-link to="/app/monitoring" class="hover:bg-blue-700 px-3 py-2 rounded-md">监测数据</router-link>
          <router-link to="/app/realtime" class="hover:bg-blue-700 px-3 py-2 rounded-md">实时监测</router-link>
          <router-link to="/app/evaluation" class="hover:bg-green-600 px-3 py-2 rounded-md">算法评估</router-link>
          <router-link to="/app/personnel" class="hover:bg-blue-700 px-3 py-2 rounded-md">人员管理</router-link>
        </div>
      </div>
    </div>
  </nav>
</template>

<script setup>
// Navbar component
</script>

<style scoped>
/* Navbar styles */
</style>