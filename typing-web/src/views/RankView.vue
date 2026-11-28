<template>
  <div>
    <h1 class="page-title">🏆 排行榜</h1>
    <p class="page-desc">与所有练习者比拼速度。每个用户在周期内取最高成绩参与排名（中文按 CPM，其余按 WPM）。</p>

    <div class="filter-bar">
      <div class="tabs" style="margin-bottom:0">
        <div class="tab" :class="{ active: type === '' }" @click="switchType('')">总榜</div>
        <div class="tab" :class="{ active: type === 'code' }" @click="switchType('code')">☕🐍 代码</div>
        <div class="tab" :class="{ active: type === 'word' }" @click="switchType('word')">📖 词汇</div>
        <div class="tab" :class="{ active: type === 'chinese' }" @click="switchType('chinese')">📜 中文</div>
        <div class="tab" :class="{ active: type === 'chinese_char' }" @click="switchType('chinese_char')">🔤 常用字</div>
      </div>
      <div class="spacer"></div>
      <div class="tabs" style="margin-bottom:0">
        <div class="tab" :class="{ active: period === 'day' }" @click="switchPeriod('day')">今日</div>
        <div class="tab" :class="{ active: period === 'week' }" @click="switchPeriod('week')">近 7 天</div>
        <div class="tab" :class="{ active: period === 'all' }" @click="switchPeriod('all')">总排行</div>
      </div>
    </div>

    <div class="card">
      <div v-if="loading" class="loading">加载中…</div>
      <div v-else-if="list.length === 0" class="empty">暂无上榜记录，快去练习抢占榜首！</div>
      <table v-else class="table">
        <thead>
          <tr>
            <th style="width:70px">排名</th>
            <th>用户</th>
            <th>类型</th>
            <th>{{ type === 'chinese' || type === 'chinese_char' ? 'CPM' : 'WPM' }}</th>
            <th>正确率</th>
            <th>成绩时间</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in list" :key="item.userId + item.recordId">
            <td>
              <span v-if="item.rank <= 3" :class="`rank-${item.rank}`">
                {{ ['🥇', '🥈', '🥉'][item.rank - 1] }}
              </span>
              <span v-else style="color:var(--text-secondary)">{{ item.rank }}</span>
            </td>
            <td style="font-weight:600">{{ item.username }}</td>
            <td><span class="tag">{{ item.type === 'code' ? '代码' : (item.type === 'chinese' ? '中文' : (item.type === 'chinese_char' ? '常用字' : '词汇')) }}</span></td>
            <td style="font-weight:700;font-size:15px">{{ item.type === 'chinese' || item.type === 'chinese_char' ? (item.cpm || 0) : item.wpm }}</td>
            <td>{{ item.accuracy }}%</td>
            <td style="color:var(--text-secondary);font-size:12.5px">{{ formatTime(item.createdAt) }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { api } from '../api'

const type = ref('')
const period = ref('all')
const loading = ref(true)
const list = ref([])

function formatTime(iso) {
  if (!iso) return ''
  const d = new Date(iso)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getMonth() + 1}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

async function load() {
  loading.value = true
  const res = await api.leaderboard(type.value, period.value)
  if (res.ok) list.value = res.data || []
  loading.value = false
}

function switchType(t) {
  type.value = t
  load()
}

function switchPeriod(p) {
  period.value = p
  load()
}

onMounted(load)
</script>
