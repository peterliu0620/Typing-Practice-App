<template>
  <div>
    <h1 class="page-title">👋 {{ greeting }}，{{ user?.nickname || user?.username }}</h1>
    <p class="page-desc">边练打字边学编程、背单词。今天也来练一组吧！</p>

    <div v-if="loading" class="loading">加载中…</div>
    <template v-else>
      <!-- 统计卡片 -->
      <div class="stat-grid">
        <div class="card stat-card">
          <div class="label">今日练习</div>
          <div class="value">{{ stats.todayPractices || 0 }} <span class="unit">次</span></div>
        </div>
        <div class="card stat-card">
          <div class="label">累计练习</div>
          <div class="value">{{ stats.totalPractices || 0 }} <span class="unit">次</span></div>
        </div>
        <div class="card stat-card">
          <div class="label">平均速度</div>
          <div class="value">{{ stats.avgWpm || 0 }} <span class="unit">WPM</span></div>
        </div>
        <div class="card stat-card">
          <div class="label">最高速度</div>
          <div class="value">{{ stats.bestWpm || 0 }} <span class="unit">WPM</span></div>
        </div>
        <div class="card stat-card">
          <div class="label">平均正确率</div>
          <div class="value">{{ stats.avgAccuracy || 0 }} <span class="unit">%</span></div>
        </div>
        <div class="card stat-card">
          <div class="label">待攻克错题</div>
          <div class="value">{{ stats.openMistakes || 0 }} <span class="unit">个</span></div>
        </div>
      </div>

      <!-- 三个练习模块 -->
      <div class="module-grid">
        <div class="card module-card" @click="$router.push('/code')">
          <div class="m-icon">☕🐍</div>
          <h3>模块一 · 编程语言打字</h3>
          <p>通过敲击真实代码片段熟悉 Java 与 Python：循环、集合、面向对象、异常处理……练打字的同时把语法刻进肌肉记忆。</p>
          <div class="m-meta">Java {{ snippetMeta.java?.count || 0 }} 题 · Python {{ snippetMeta.python?.count || 0 }} 题 →</div>
        </div>
        <div class="card module-card" @click="$router.push('/word')">
          <div class="m-icon">📖</div>
          <h3>模块二 · 英文词汇打字</h3>
          <p>看释义拼写单词，或看单词巩固拼写。内置英语六级与考研核心词库，按单元推进，错词自动进错题本。</p>
          <div class="m-meta">六级 {{ wordMeta.cet6?.count || 0 }} 词 · 考研 {{ wordMeta.kaoyan?.count || 0 }} 词 →</div>
        </div>
        <div class="card module-card" @click="$router.push('/chinese')">
          <div class="m-icon">📜</div>
          <h3>模块三 · 中文打字</h3>
          <p>从古诗词、名言警句到经典古文与散文名篇，逐字照打；也可以练 350 个最常用汉字，看拼音输汉字。中文标点同样要输入，速度按 CPM（字/分）评定。</p>
          <div class="m-meta">古诗词 {{ chineseMeta.poetry?.count || 0 }} 篇 · 古文 {{ chineseMeta.classic?.count || 0 }} 篇 · 常用字 {{ charMeta.count || 0 }} 字 →</div>
        </div>
      </div>

      <!-- 打卡入口 -->
      <div class="card" style="margin-top:16px;display:flex;justify-content:space-between;align-items:center">
        <div>
          <div style="font-weight:600">📅 每日打卡</div>
          <div style="font-size:13px;color:var(--text-secondary);margin-top:4px">
            <span v-if="checkinInfo.checkedToday">今日已打卡 · 连续 {{ checkinInfo.streakDays }} 天 🔥</span>
            <span v-else>今天还没打卡，坚持每天打卡解锁成就徽章</span>
          </div>
        </div>
        <button class="btn-primary" :disabled="checkinInfo.checkedToday" @click="doCheckin">
          {{ checkinInfo.checkedToday ? '已打卡' : '打卡' }}
        </button>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { api } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const user = computed(() => userStore.user)
const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 12) return '早上好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const loading = ref(true)
const stats = reactive({})
const snippetMeta = reactive({ java: null, python: null })
const wordMeta = reactive({ cet6: null, kaoyan: null })
const chineseMeta = reactive({ poetry: null, quote: null, classic: null, prose: null })
const charMeta = reactive({})
const checkinInfo = reactive({ checkedToday: false, streakDays: 0, totalDays: 0, monthDays: [] })

onMounted(async () => {
  const [statsRes, snippetRes, wordRes, chineseRes, checkinRes, charRes] = await Promise.all([
    api.stats(),
    api.snippetMeta(),
    api.wordMeta(),
    api.chineseMeta(),
    api.myCheckin(),
    api.charMeta()
  ])
  if (statsRes.ok) Object.assign(stats, statsRes.data)
  if (snippetRes.ok) Object.assign(snippetMeta, snippetRes.data)
  if (wordRes.ok) Object.assign(wordMeta, wordRes.data)
  if (chineseRes.ok) Object.assign(chineseMeta, chineseRes.data)
  if (checkinRes.ok) Object.assign(checkinInfo, checkinRes.data)
  if (charRes.ok) Object.assign(charMeta, charRes.data)
  loading.value = false
})

async function doCheckin() {
  const res = await api.checkin()
  if (res.ok) {
    checkinInfo.checkedToday = true
    checkinInfo.streakDays = res.data.streakDays
    checkinInfo.totalDays = (checkinInfo.totalDays || 0) + 1
  }
}
</script>
