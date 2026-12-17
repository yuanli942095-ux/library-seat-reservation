<template>
  <div>
    <h1 class="page-title">我的预约</h1>
    <p class="page-note">每个状态只出现它允许的操作。</p>
    <div class="panel">
      <el-table :data="records">
        <el-table-column prop="roomName" label="阅览室" />
        <el-table-column prop="seatNo" label="座位" width="90" />
        <el-table-column prop="reserveDate" label="日期" width="120" />
        <el-table-column label="时段"><template #default="{ row }">{{ (row.slots || []).join('、') }}</template></el-table-column>
        <el-table-column prop="statusLabel" label="状态" width="90" />
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" link type="primary" @click="act(row, 'check-in')">签到</el-button>
            <el-button v-if="row.status === 'PENDING'" link @click="act(row, 'cancel')">取消</el-button>
            <el-button v-if="row.status === 'IN_USE'" link @click="act(row, 'leave')">暂离</el-button>
            <el-button v-if="row.status === 'TEMP_LEAVE'" link @click="act(row, 'back')">返回</el-button>
            <el-button v-if="row.status === 'IN_USE' || row.status === 'TEMP_LEAVE'" link @click="act(row, 'finish')">结束</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'
const records = ref([])
async function load() { records.value = await http.get('/api/reservations/mine') }
async function act(row, action) {
  await http.post(`/api/reservations/${row.id}/${action}`)
  ElMessage.success('已更新')
  load()
}
onMounted(load)
</script>
