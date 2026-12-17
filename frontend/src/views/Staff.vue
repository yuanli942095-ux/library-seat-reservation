<template>
  <div>
    <h1 class="page-title">馆员工作台</h1>
    <p class="page-note">核对今日预约，登记占座违约，停用座位，发布公告，并调整全部预约规则。</p>
    <el-button type="primary" @click="patrol">立即扫描违约</el-button>

    <div class="panel" style="margin-top:16px">
      <h3>今日预约</h3>
      <el-table :data="today">
        <el-table-column prop="realName" label="读者" width="100" />
        <el-table-column prop="seatNo" label="座位" width="90" />
        <el-table-column prop="roomName" label="阅览室" width="120" />
        <el-table-column prop="statusLabel" label="状态" width="100" />
        <el-table-column label="时段"><template #default="{ row }">{{ (row.slots || []).join('、') }}</template></el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button v-if="canViolate(row)" link type="danger" @click="violate(row)">记违约</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="panel" style="margin-top:16px">
      <h3>违约记录</h3>
      <el-table :data="violations">
        <el-table-column prop="realName" label="读者" width="100" />
        <el-table-column prop="typeLabel" label="类型" width="120" />
        <el-table-column prop="creditAfter" label="扣后信用分" width="120" />
        <el-table-column label="申诉" width="100">
          <template #default="{ row }">{{ row.appealed === 1 ? '已申诉' : '未申诉' }}</template>
        </el-table-column>
      </el-table>
    </div>

    <div class="panel" style="margin-top:16px">
      <h3>座位启停</h3>
      <el-select v-model="roomId" style="width:220px;margin-bottom:12px" @change="loadSeats">
        <el-option v-for="room in rooms" :key="room.id" :label="room.name" :value="room.id" />
      </el-select>
      <el-table :data="seats" max-height="360">
        <el-table-column prop="seatNo" label="座位号" width="120" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">{{ row.status === 'DISABLED' ? '停用' : '空闲' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button link @click="toggle(row)">{{ row.status === 'DISABLED' ? '启用' : '停用' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="panel" style="margin-top:16px">
      <h3>发布公告</h3>
      <el-form label-width="72px">
        <el-form-item label="标题"><el-input v-model="notice.title" /></el-form-item>
        <el-form-item label="内容"><el-input v-model="notice.content" type="textarea" :rows="3" /></el-form-item>
        <el-button type="primary" @click="publish">发布</el-button>
      </el-form>
    </div>

    <div class="panel" style="margin-top:16px">
      <h3>预约规则</h3>
      <el-form label-width="120px" class="rule-form">
        <el-form-item label="每日小时"><el-input-number v-model="rule.maxHoursPerDay" :min="2" :max="14" /></el-form-item>
        <el-form-item label="提前天数"><el-input-number v-model="rule.maxAdvanceDays" :min="0" :max="14" /></el-form-item>
        <el-form-item label="可提前签到"><el-input-number v-model="rule.checkInEarlyMin" :min="0" :max="120" /></el-form-item>
        <el-form-item label="迟到签到"><el-input-number v-model="rule.checkInWindowMin" :min="1" :max="120" /></el-form-item>
        <el-form-item label="暂离时限"><el-input-number v-model="rule.tempLeaveLimitMin" :min="1" :max="180" /></el-form-item>
        <el-form-item label="信用分下限"><el-input-number v-model="rule.minCreditToReserve" :min="0" :max="100" /></el-form-item>
        <el-form-item label="违约扣分"><el-input-number v-model="rule.violationPenalty" :min="1" :max="100" /></el-form-item>
        <el-button type="primary" @click="saveRule">保存</el-button>
      </el-form>
    </div>
  </div>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const today = ref([])
const violations = ref([])
const rooms = ref([])
const roomId = ref(null)
const seats = ref([])
const rule = reactive({})
const notice = reactive({ title: '', content: '' })

function todayStr() {
  const now = new Date()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return now.getFullYear() + '-' + month + '-' + day
}

function canViolate(row) {
  return row.status === 'PENDING' || row.status === 'IN_USE' || row.status === 'TEMP_LEAVE'
}

async function loadSeats() {
  if (!roomId.value) {
    seats.value = []
    return
  }
  seats.value = await http.get('/api/seats', { params: { roomId: roomId.value, date: todayStr() } })
}

async function load() {
  today.value = await http.get('/api/reservations/today')
  violations.value = await http.get('/api/violations')
  Object.assign(rule, await http.get('/api/rules'))
  rooms.value = await http.get('/api/rooms')
  if (!roomId.value && rooms.value.length) {
    roomId.value = rooms.value[0].id
  }
  await loadSeats()
}

async function patrol() {
  const hits = await http.post('/api/patrol/run')
  ElMessage.success('本次处理 ' + hits + ' 条')
  await load()
}

async function violate(row) {
  await http.post('/api/reservations/' + row.id + '/violate')
  ElMessage.success('已记违约')
  await load()
}

async function toggle(row) {
  await http.post('/api/seats/' + row.id + '/toggle')
  await loadSeats()
}

async function publish() {
  await http.post('/api/announcements', { title: notice.title, content: notice.content })
  notice.title = ''
  notice.content = ''
  ElMessage.success('公告已发布')
}

async function saveRule() {
  await http.post('/api/rules', rule)
  ElMessage.success('规则已更新')
}

onMounted(load)
</script>
