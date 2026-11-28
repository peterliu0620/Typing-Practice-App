<template>
  <div>
    <h1 class="page-title">📜 中文打字练习</h1>
    <p class="page-desc">古诗词、名言警句、经典古文、散文名篇逐字照打；常用字看拼音输汉字。中文标点同样要输入，速度按 CPM（字/分）计算。</p>

    <!-- 分类切换 -->
    <div class="tabs">
      <div class="tab" :class="{ active: category === 'poetry' }" @click="switchCategory('poetry')">📜 古诗词</div>
      <div class="tab" :class="{ active: category === 'quote' }" @click="switchCategory('quote')">💬 名言警句</div>
      <div class="tab" :class="{ active: category === 'classic' }" @click="switchCategory('classic')">📖 经典古文</div>
      <div class="tab" :class="{ active: category === 'prose' }" @click="switchCategory('prose')">✒️ 散文名篇</div>
      <div class="tab" :class="{ active: category === 'char' }" @click="switchCategory('char')">🔤 常用字</div>
      <div class="spacer" style="flex:1"></div>
      <button v-if="category !== 'char'" class="btn-primary btn-sm" @click="startRandom" :disabled="loading">🎲 随机来一篇</button>
      <button v-else class="btn-primary btn-sm" @click="startRandomChars" :disabled="charLoading">🎲 随机 25 字</button>
    </div>

    <!-- ========== 常用字视图 ========== -->
    <template v-if="category === 'char'">
      <div class="filter-bar">
        <select v-model.number="charDifficulty" @change="loadChars">
          <option :value="0">全部难度</option>
          <option :value="1">★ 入门（Unit 1-5）</option>
          <option :value="2">★★ 进阶（Unit 6-10）</option>
          <option :value="3">★★★ 高级（Unit 11-14）</option>
        </select>
        <div class="spacer"></div>
        <input v-model="charKeyword" placeholder="搜索汉字 / 拼音 / 组词" style="width:200px" @keyup.enter="loadChars" />
        <button class="btn-ghost btn-sm" @click="loadChars">搜索</button>
        <span style="font-size:12px;color:var(--text-secondary)">共 {{ charTotal }} 字</span>
      </div>

      <!-- 单元入口网格 -->
      <div class="unit-grid">
        <div
          v-for="u in charUnits"
          :key="u"
          class="unit-card"
          @click="startUnit(u)"
        >
          <div class="u-name">Unit {{ u }}</div>
          <div class="u-diff">
            <i v-for="n in 3" :key="n" :class="{ on: n <= unitDifficulty(u) }"></i>
          </div>
          <div class="u-count">{{ unitCount(u) }} 字</div>
        </div>
      </div>

      <div v-if="charLoading" class="loading">加载中…</div>
      <div v-else-if="charList.length === 0" class="empty">该条件下暂无内容，换个筛选试试</div>
      <div v-else class="char-grid">
        <div v-for="item in charList" :key="item.id" class="char-card">
          <div class="cc-ch">{{ item.ch }}</div>
          <div class="cc-pinyin">{{ item.pinyin }}</div>
          <div class="cc-word">{{ item.word }}</div>
        </div>
      </div>
    </template>

    <!-- ========== 文章视图 ========== -->
    <template v-else>
      <div class="filter-bar">
        <select v-model.number="difficulty" @change="load">
          <option :value="0">全部难度</option>
          <option :value="1">★ 入门（短句）</option>
          <option :value="2">★★ 进阶</option>
          <option :value="3">★★★ 高级</option>
        </select>
        <div class="spacer"></div>
        <input v-model="keyword" placeholder="搜索标题 / 作者 / 正文" style="width:200px" @keyup.enter="load" />
        <button class="btn-ghost btn-sm" @click="load">搜索</button>
        <span style="font-size:12px;color:var(--text-secondary)">共 {{ total }} 篇</span>
      </div>

      <div v-if="loading" class="loading">加载中…</div>
      <div v-else-if="list.length === 0" class="empty">该条件下暂无内容，换个筛选试试</div>
      <div v-else>
        <div v-for="item in list" :key="item.id" class="list-item" @click="start(item)">
          <div style="min-width:0">
            <div class="li-title">
              {{ item.title }}
              <span v-if="item.author" style="font-weight:400;color:var(--text-secondary);font-size:12px;margin-left:6px">{{ item.author }}</span>
            </div>
            <div v-if="item.comment" class="li-desc">{{ item.comment }}</div>
          </div>
          <div class="li-meta">
            <span class="difficulty-dot">
              <i v-for="n in 3" :key="n" :class="{ on: n <= item.difficulty }"></i>
            </span>
            <span>{{ item.charCount }} 字</span>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../api'

const router = useRouter()
const category = ref('poetry') // poetry 古诗词 / quote 名言警句 / classic 经典古文 / prose 散文名篇 / char 常用字
const difficulty = ref(0)
const keyword = ref('')
const loading = ref(true)
const list = ref([])
const total = ref(0)
const meta = ref({})

// 常用字
const charDifficulty = ref(0)
const charKeyword = ref('')
const charLoading = ref(true)
const charList = ref([])
const charTotal = ref(0)
const charMeta = ref({ units: [], unitInfo: {} })

const charUnits = computed(() => charMeta.value.units || [])

function unitDifficulty(u) {
  return charMeta.value.unitInfo?.['unit' + u]?.difficulty || (u <= 5 ? 1 : (u <= 10 ? 2 : 3))
}

function unitCount(u) {
  return charMeta.value.unitInfo?.['unit' + u]?.count || 25
}

function switchCategory(c) {
  category.value = c
  difficulty.value = 0
  keyword.value = ''
  charDifficulty.value = 0
  charKeyword.value = ''
  if (c === 'char') {
    loadChars()
  } else {
    load()
  }
}

async function load() {
  loading.value = true
  const res = await api.chineseTexts({
    category: category.value,
    difficulty: difficulty.value,
    keyword: keyword.value,
    size: 60
  })
  if (res.ok) {
    list.value = res.data.list || []
    total.value = res.data.total || 0
  }
  loading.value = false
}

async function loadChars() {
  charLoading.value = true
  const res = await api.commonChars({
    unit: 0,
    difficulty: charDifficulty.value,
    keyword: charKeyword.value,
    size: 200
  })
  if (res.ok) {
    charList.value = res.data.list || []
    charTotal.value = res.data.total || 0
  }
  charLoading.value = false
}

async function startRandom() {
  loading.value = true
  const res = await api.randomChineseText(category.value)
  loading.value = false
  if (res.ok) go(res.data)
}

function start(item) {
  go(item)
}

function go(item) {
  router.push(`/typing/chinese/${item.id}`)
}

/* ============ 常用字入口 ============ */
function startUnit(u) {
  router.push(`/typing/char?unit=${u}`)
}

function startRandomChars() {
  router.push('/typing/char?random=1')
}

onMounted(async () => {
  const [m, cm] = await Promise.all([api.chineseMeta(), api.charMeta()])
  if (m.ok) meta.value = m.data
  if (cm.ok) charMeta.value = cm.data
  if (category.value === 'char') {
    await loadChars()
  } else {
    await load()
  }
})
</script>
