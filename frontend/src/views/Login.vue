<template>
  <div class="login-wrap">
    <section class="login-story">
      <h1>到馆之前，<br>先把座位订好。</h1>
      <p>按日期和时段查看空座，签到、暂离、返回、结束，超时由系统记违约并扣信用分。</p>
    </section>
    <section class="login-form">
      <div class="login-card">
        <h2>登录</h2>
        <el-form @submit.prevent="submit">
          <el-form-item><el-input v-model="form.username" placeholder="账号" /></el-form-item>
          <el-form-item><el-input v-model="form.password" type="password" placeholder="密码" show-password /></el-form-item>
          <el-button type="primary" style="width:100%" @click="submit">进入系统</el-button>
        </el-form>
        <p class="page-note" style="margin-top:16px">读者 2023001 / 123456<br>馆员 admin / admin123</p>
      </div>
    </section>
  </div>
</template>
<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api'
const router = useRouter()
const form = reactive({ username: '2023001', password: '123456' })
async function submit() {
  const data = await http.post('/api/auth/login', form)
  localStorage.setItem('token', data.token)
  localStorage.setItem('user', JSON.stringify(data.user))
  router.push('/')
}
</script>
