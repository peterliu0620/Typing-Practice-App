<template>
  <div>
    <h1 class="page-title">☕🐍 编程语言打字练习</h1>
    <p class="page-desc">选择语言与知识点，通过真实代码片段练习打字。灰色为待输入，红色为错误。</p>

    <!-- 语言切换 -->
    <div class="tabs">
      <div class="tab" :class="{ active: lang === 'java' }" @click="switchLang('java')">☕ Java</div>
      <div class="tab" :class="{ active: lang === 'python' }" @click="switchLang('python')">🐍 Python</div>
      <div class="spacer" style="flex:1"></div>
      <button class="btn-primary btn-sm" @click="randomStart" :disabled="loading">🎲 随机来一题</button>
    </div>

    <!-- 筛选栏 -->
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../api'

const router = useRouter()
const lang = ref('java')
const category = ref('')
const difficulty = ref(0)
const keyword = ref('')
const loading = ref(true)
const list = ref([])
const meta = reactive({})

const CATEGORY_NAMES = {
  basic: '基础语法',
  oop: '面向对象',
  collection: '集合框架',
  exception: '异常处理',
  common: '常用 API',
  file_io: '文件与 IO'
}

function categoryName(c) {
  return CATEGORY_NAMES[c] || c
}

function switchLang(l) {
  lang.value = l
  category.value = ''
  difficulty.value = 0
  keyword.value = ''
  load()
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

async function randomStart() {
  const res = await api.randomSnippet(lang.value)
  if (res.ok) {
    router.push(`/typing/code/${res.data.id}?lang=${lang.value}`)
  }
}

function start(item) {
  router.push(`/typing/code/${item.id}?lang=${lang.value}`)
}

onMounted(async () => {
  const res = await api.snippetMeta()
  if (res.ok) Object.assign(meta, res.data)
  await load()
})
</script>
