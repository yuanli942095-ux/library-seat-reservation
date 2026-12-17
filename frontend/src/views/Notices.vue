<template>
  <div>
    <h1 class="page-title">通知与违约</h1>
    <div class="grid-2">
      <div class="panel">
        <h3>站内通知</h3>
        <article v-for="item in notices" :key="item.id" style="padding:8px 0; border-bottom:1px solid var(--line)">
          <strong>{{ item.noticeType }}</strong>
          <span v-if="item.readFlag === 0"> · 未读</span>
          <p class="page-note">{{ item.content }}</p>
          <el-button v-if="item.readFlag === 0" link @click="read(item)">标为已读</el-button>
        </article>
      </div>
      <div class="panel">
        <h3>违约记录</h3>
        <el-table :data="violations">
          <el-table-column label="类型"><template #default="{ row }">{{ row.typeLabel || row.violationType }}</template></el-table-column>
          <el-table-column prop="creditAfter" label="扣后信用分" width="110" />
          <el-table-column label="申诉" width="100">
            <template #default="{ row }">
              <el-button v-if="row.appealed === 0 && role === 'READER'" link @click="appeal(row)">申诉</el-button>
              <span v-else>{{ row.appealed === 1 ? '已申诉' : '' }}</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../api'

const notices = ref([])
const violations = ref([])
const role = JSON.parse(localStorage.getItem('user') || '{}').role
async function load() {
  notices.value = await http.get('/api/notifications')
  violations.value = await http.get('/api/violations')
}
async function read(item) { await http.post(`/api/notifications/${item.id}/read`); load() }
async function appeal(row) { await http.post(`/api/violations/${row.id}/appeal`); load() }
onMounted(load)
</script>
