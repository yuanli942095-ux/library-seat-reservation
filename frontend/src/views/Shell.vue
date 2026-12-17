<template>
  <div class="shell">
    <aside class="side">
      <div class="brand">座位预约<span>LIBRARY</span></div>
      <router-link class="nav-link" to="/">首页</router-link>
      <router-link class="nav-link" to="/seats">查座预约</router-link>
      <router-link v-if="role === 'READER'" class="nav-link" to="/reservations">我的预约</router-link>
      <router-link class="nav-link" to="/notices">通知</router-link>
      <router-link v-if="role === 'STAFF'" class="nav-link" to="/staff">馆员工作台</router-link>
      <div class="side-foot">
        <div>{{ user.realName }} · {{ role === 'STAFF' ? '馆员' : '读者' }}</div>
        <div v-if="role === 'READER'">信用分 {{ user.creditScore }}</div>
        <el-button link style="color:#f6f1e6" @click="logout">退出</el-button>
      </div>
    </aside>
    <main class="main"><router-view /></main>
  </div>
</template>
<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
const router = useRouter()
const user = computed(() => JSON.parse(localStorage.getItem('user') || '{}'))
const role = computed(() => user.value.role)
function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  router.push('/login')
}
</script>
