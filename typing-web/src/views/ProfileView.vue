<template>
  <div>
    <h1 class="page-title">🎖️ 打卡与成就</h1>
    <p class="page-desc">每天坚持练习并打卡，解锁全部成就徽章。</p>

    <div class="profile-grid">
      <!-- 打卡日历 -->
      <div class="card">
        <div style="display:flex;justify-content:space-between;align-items:center">
          <div style="font-weight:600">📅 本月打卡</div>
          <button class="btn-primary btn-sm" :disabled="info.checkedToday" @click="doCheckin">
            {{ info.checkedToday ? '今日已打卡' : '打卡' }}
          </button>
        </div>
        <div style="display:flex;gap:18px;margin-top:14px;font-size:13px;color:var(--text-secondary)">
          <span>🔥 连续 <b style="color:var(--text)">{{ info.streakDays }}</b> 天</span>
          <span>📅 累计 <b style="color:var(--text)">{{ info.totalDays }}</b> 天</span>
        </div>
        <div class="calendar">
          <div
            v-for="d in monthCells"
            :key="d.day"
            class="cal-cell"
            :class="{ checked: info.monthDays?.includes(d.day), today: d.isToday }"
          >
            {{ d.day }}
          </div>
        </div>
      </div>

      <!-- 成就墙 -->
      <div class="card">
        <div style="font-weight:600">🏅 成就墙（{{ myAchievements.length }}/{{ allAchievements.length }}）</div>
        <div class="achv-grid">
          <div
            v-for="a in allAchievements"
            :key="a.code"
            class="achv-item"
            :class="{ locked: !hasAchievement(a.code) }"
          >
            <div class="a-icon">{{ a.icon }}</div>
            <div class="a-name">{{ a.name }}</div>
            <div class="a-desc">{{ a.desc }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { api } from '../api'

const info = reactive({ checkedToday: false, streakDays: 0, totalDays: 0, monthDays: [] })
const myAchievements = ref([])

const allAchievements = [
  { code: 'first_practice', icon: '🌱', name: '初出茅庐', desc: '完成第一次练习' },
  { code: 'speed_60', icon: '⚡', name: '快如闪电', desc: '速度达到 60 WPM' },
  { code: 'speed_80', icon: '🚀', name: '键盘飞舞', desc: '速度达到 80 WPM' },
  { code: 'accuracy_100', icon: '🎯', name: '完美主义', desc: '一次 100% 正确率' },
  { code: 'streak_3', icon: '🔥', name: '坚持不懈', desc: '连续打卡 3 天' },
  { code: 'streak_7', icon: '💎', name: '一周坚持', desc: '连续打卡 7 天' },
  { code: 'polyglot', icon: '🌟', name: '双语达人', desc: '代码与词汇都有涉猎' },
  { code: 'trilingual', icon: '🏅', name: '三全其美', desc: '代码、词汇与中文都有涉猎' }
]

function hasAchievement(code) {
  return myAchievements.value.some(a => a.code === code)
}

const monthCells = computed(() => {
  const now = new Date()
  const days = new Date(now.getFullYear(), now.getMonth() + 1, 0).getDate()
  const today = now.getDate()
  return Array.from({ length: days }, (_, i) => ({
    day: i + 1,
    isToday: i + 1 === today
  }))
})

async function doCheckin() {
  const res = await api.checkin()
  if (res.ok) {
    info.checkedToday = true
    info.streakDays = res.data.streakDays
    info.totalDays = (info.totalDays || 0) + 1
    if (!info.monthDays.includes(new Date().getDate())) {
      info.monthDays = [...(info.monthDays || []), new Date().getDate()]
    }
  }
}

onMounted(async () => {
  const [checkinRes, achvRes] = await Promise.all([api.myCheckin(), api.achievements()])
  if (checkinRes.ok) Object.assign(info, checkinRes.data)
  if (achvRes.ok) myAchievements.value = achvRes.data || []
})
</script>
