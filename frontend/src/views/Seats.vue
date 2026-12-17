<template>
  <div>
    <h1 class="page-title">查座预约</h1>
    <p class="page-note">一楼 80 座、二楼 72 座，共 152 座。点一个空座，再勾选时段。</p>
    <div class="panel" style="margin-bottom:16px">
      <el-select v-model="roomId" placeholder="阅览室" style="width:180px; margin-right:8px" @change="search">
        <el-option v-for="room in rooms" :key="room.id" :label="room.name" :value="room.id" />
      </el-select>
      <el-date-picker v-model="date" type="date" value-format="YYYY-MM-DD" @change="search" />
      <span class="page-note" style="margin-left:12px">本室 {{ seats.length }} 座，可约 {{ freeCount }} 座</span>
    </div>
    <div class="seat-map">
      <button v-for="seat in seats" :key="seat.id" class="seat-cell" :class="tone(seat)" @click="open(seat)">
        <b>{{ seat.seatNo }}</b>
        <small>{{ seat.seatType }}{{ seat.hasPower === 1 ? ' · 电' : '' }}</small>
      </button>
    </div>
    <el-dialog v-model="visible" :title="current ? current.seatNo : ''" width="420px">
      <p v-if="current">{{ current.seatType }}<span v-if="current.hasPower === 1"> · 有电源</span></p>
      <el-checkbox v-for="slot in (current && current.slots) || []" :key="slot.code" :disabled="!slot.free" v-model="picked[slot.code]">
        {{ slot.label }}{{ slot.free ? '' : '（已占）' }}
      </el-checkbox>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="reserve">预约</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const rooms = ref([])
const roomId = ref()
const date = ref(new Date().toISOString().slice(0, 10))
const seats = ref([])
const visible = ref(false)
const current = ref(null)
const picked = reactive({})
const role = JSON.parse(localStorage.getItem('user') || '{}').role

const freeCount = computed(() => seats.value.filter((seat) => tone(seat) === 'free').length)

function tone(seat) {
  if (seat.status !== 'IDLE') return 'off'
  return seat.slots.some((slot) => slot.free) ? 'free' : 'full'
}
async function search() {
  if (!roomId.value) return
  seats.value = await http.get('/api/seats', { params: { roomId: roomId.value, date: date.value } })
}
function open(seat) {
  if (role !== 'READER') return
  if (seat.status !== 'IDLE') {
    ElMessage.warning('该座位已停用')
    return
  }
  current.value = seat
  Object.keys(picked).forEach((key) => delete picked[key])
  seat.slots.forEach((slot) => { picked[slot.code] = false })
  visible.value = true
}
async function reserve() {
  const slotCodes = current.value.slots.filter((slot) => picked[slot.code]).map((slot) => slot.code)
  if (!slotCodes.length) {
    ElMessage.warning('请选择时段')
    return
  }
  const result = await http.post('/api/reservations', { seatId: current.value.id, reserveDate: date.value, slotCodes })
  ElMessage.success('预约成功，签到截止 ' + String(result.checkInDeadline).replace('T', ' ').slice(0, 16))
  visible.value = false
  search()
}
onMounted(async () => {
  rooms.value = await http.get('/api/rooms')
  roomId.value = rooms.value[0] && rooms.value[0].id
  await search()
})
</script>
