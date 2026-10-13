<template>
  <div>
    <h1 class="page-title">☕🐍 编程打字专项训练</h1>
    <p class="page-desc">按编程语言的真实打字习惯训练：练符号配对、运算符、关键字，或照着代码结构补全细节。</p>

    <!-- 语言切换 -->
    <div class="tabs">
      <div class="tab" :class="{ active: lang === 'java' }" @click="switchLang('java')">☕ Java</div>
      <div class="tab" :class="{ active: lang === 'python' }" @click="switchLang('python')">🐍 Python</div>
      <div class="spacer" style="flex:1"></div>
      <button class="btn-primary btn-sm" @click="randomStart" :disabled="loading">
        {{ mode === 'symbol' ? '🎲 随机一组符号' : '🎲 随机来一题' }}
      </button>
    </div>

    <!-- 练习模式 -->
    <div class="module-grid" style="margin-bottom:16px">
      <div class="card module-card" :class="{ active: mode === 'symbols' }" @click="switchMode('symbols')">
        <div class="m-icon">⌨️</div>
        <h3>符号专项</h3>
        <p>集中练编程高频符号：括号配对、组合运算符、标点与关键字，短小高密度。</p>
        <div class="m-meta">{{ mode === 'symbols' ? '正在练习 ▸' : '开始练习 →' }}</div>
      </div>
      <div class="card module-card" :class="{ active: mode === 'cloze' }" @click="switchMode('cloze')">
        <div class="m-icon">🧩</div>
        <h3>代码补全</h3>
        <p>给一段真实代码留出关键位置，照着结构补全细节，贴近日常写代码。</p>
        <div class="m-meta">{{ mode === 'cloze' ? '正在练习 ▸' : '开始练习 →' }}</div>
      </div>
      <div class="card module-card" :class="{ active: mode === 'full' }" @click="switchMode('full')">
        <div class="m-icon">📄</div>
        <h3>整段抄写</h3>
        <p>完整敲下一段代码，适合熟悉语法结构后再做整体练习。</p>
        <div class="m-meta">{{ mode === 'full' ? '正在练习 ▸' : '开始练习 →' }}</div>
      </div>
    </div>

    <!-- ============ 符号专项 ============ -->
    <template v-if="mode === 'symbols'">
      <div class="filter-bar">
        <select v-model="symbolCategory" @change="loadSymbols">
          <option value="">全部分类</option>
          <option v-for="c in symbolMeta[lang]?.categories || []" :key="c" :value="c">{{ symbolCatName(c) }}</option>
        </select>
        <select v-model="difficulty" @change="loadSymbols">
          <option :value="0">全部难度</option>
          <option :value="1">★ 入门</option>
          <option :value="2">★★ 进阶</option>
          <option :value="3">★★★ 高级</option>
        </select>
        <div class="spacer"></div>
        <span style="font-size:12px;color:var(--text-secondary)">
          共 {{ symbolTotal }} 组 · 点击即刻开始
        </span>
      </div>

      <div v-if="loading" class="loading">加载中…</div>
      <div v-else-if="symbols.length === 0" class="empty">该分类下暂无内容</div>
      <div v-else class="symbol-grid">
        <div
          v-for="s in symbols"
          :key="s.id"
          class="symbol-card"
          @click="startSymbol(s)"
        >
          <div class="sc-text">{{ s.text }}</div>
          <div class="sc-foot">
            <span class="sc-hint">{{ s.hint }}</span>
            <span class="difficulty-dot">
              <i v-for="n in 3" :key="n" :class="{ on: n <= s.difficulty }"></i>
            </span>
          </div>
        </div>
      </div>
    </template>

    <!-- ============ 代码补全 / 整段抄写 ============ -->
    <template v-else>
      <div class="filter-bar">
        <select v-model="category" @change="load">
          <option value="">全部分类</option>
          <option v-for="c in meta[lang]?.categories || []" :key="c" :value="c">{{ categoryName(c) }}</option>
        </select>
        <select v-model="difficulty" @change="load">
          <option :value="0">全部难度</option>
          <option :value="1">★ 入门</option>
          <option :value="2">★★ 进阶</option>
          <option :value="3">★★★ 高级</option>
        </select>
        <div class="spacer"></div>
        <input v-model="keyword" placeholder="搜索标题关键词" style="width:180px" @keyup.enter="load" />
        <button class="btn-ghost btn-sm" @click="load">搜索</button>
      </div>

      <div v-if="loading" class="loading">加载中…</div>
      <div v-else-if="list.length === 0" class="empty">没有找到匹配的代码片段，换个条件试试</div>
      <div v-else>
        <div
          v-for="item in list"
          :key="item.id"
          class="list-item"
          @click="start(item)"
        >
          <div>
            <div class="li-title">{{ item.title }}</div>
            <div class="li-desc">{{ item.description }}</div>
          </div>
          <div class="li-meta">
            <span class="difficulty-dot">
              <i v-for="n in 3" :key="n" :class="{ on: n <= item.difficulty }"></i>
            </span>
            <span>{{ item.charCount }} 字符</span>
            <span class="tag">{{ categoryName(item.category) }}</span>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../api'

const router = useRouter()
const lang = ref('java')
const mode = ref('symbols')     // symbols 符号专项 / cloze 代码补全 / full 整段抄写
const category = ref('')
const keyword = ref('')
const difficulty = ref(0)
const loading = ref(true)
const list = ref([])
const meta = reactive({})

const symbolCategory = ref('')
const symbols = ref([])
const symbolTotal = ref(0)
const symbolMeta = reactive({})

const CATEGORY_NAMES = {
  basic: '基础语法',
  oop: '面向对象',
  collection: '集合框架',
  exception: '异常处理',
  common: '常用 API',
  file_io: '文件与 IO'
}

const SYMBOL_CAT_NAMES = {
  bracket: '括号配对',
  operator: '运算符',
  punct: '标点符号',
  keyword: '关键字',
  structure: '代码结构'
}

function categoryName(c) {
  return CATEGORY_NAMES[c] || c
}

function symbolCatName(c) {
  return SYMBOL_CAT_NAMES[c] || c
}

function switchLang(l) {
  lang.value = l
  category.value = ''
  symbolCategory.value = ''
  difficulty.value = 0
  keyword.value = ''
  reload()
}

function switchMode(m) {
  mode.value = m
  difficulty.value = 0
  reload()
}

function reload() {
  if (mode.value === 'symbols') loadSymbols()
  else load()
}

async function load() {
  loading.value = true
  const res = await api.snippets({
    lang: lang.value,
    category: category.value,
    difficulty: difficulty.value,
    keyword: keyword.value,
    size: 50
  })
  if (res.ok) list.value = res.data.list || []
  loading.value = false
}

async function loadSymbols() {
  loading.value = true
  const res = await api.symbols({
    lang: lang.value,
    category: symbolCategory.value,
    difficulty: difficulty.value,
    size: 200
  })
  if (res.ok) {
    symbols.value = res.data.list || []
    symbolTotal.value = res.data.total || 0
  }
  loading.value = false
}

async function randomStart() {
  if (mode.value === 'symbols') {
    const res = await api.randomSymbols(lang.value, symbolCategory.value, difficulty.value, 6)
    if (!res.ok || !res.data?.length) return
    sessionStorage.setItem('typing_symbols', JSON.stringify({
      lang: lang.value,
      symbols: res.data
    }))
    router.push(`/typing/symbol?lang=${lang.value}`)
  } else {
    const res = await api.randomSnippet(lang.value)
    if (res.ok) {
      router.push(`/typing/code/${res.data.id}?lang=${lang.value}&mode=${mode.value}`)
    }
  }
}

/** 点击一组符号：以该组为起点，向后取 6 条做连续练习 */
function startSymbol(s) {
  const idx = symbols.value.findIndex(x => x.id === s.id)
  const from = idx >= 0 ? idx : 0
  let group = symbols.value.slice(from, from + 6)
  if (group.length < 3) group = symbols.value.slice(0, 6)
  sessionStorage.setItem('typing_symbols', JSON.stringify({
    lang: lang.value,
    symbols: group
  }))
  router.push(`/typing/symbol?lang=${lang.value}`)
}

function start(item) {
  router.push(`/typing/code/${item.id}?lang=${lang.value}&mode=${mode.value}`)
}

onMounted(async () => {
  const [m1, m2] = await Promise.all([api.snippetMeta(), api.symbolMeta()])
  if (m1.ok) Object.assign(meta, m1.data)
  if (m2.ok) Object.assign(symbolMeta, m2.data)
  await loadSymbols()
})
</script>
