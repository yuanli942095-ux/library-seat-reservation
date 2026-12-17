<template>
  <div>
    <h1 class="page-title">图书馆座位预约</h1>
    <p class="page-note">先选阅览室、日期和时段，再锁定座位。</p>
    <div class="panel">
      <article v-for="item in list" :key="item.id" style="margin-bottom:14px">
        <strong>{{ item.title }}</strong>
        <p class="page-note">{{ item.content }}</p>
      </article>
    </div>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import http from '../api'
const list = ref([])
onMounted(async () => {
  list.value = await http.get('/api/announcements')
  const profile = await http.get('/api/auth/profile')
  localStorage.setItem('user', JSON.stringify(profile))
})
</script>
