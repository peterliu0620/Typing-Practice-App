<template>
  <div>
    <h1 class="page-title">📖 英文词汇打字练习</h1>
    <p class="page-desc">选择词书与范围，看释义拼写单词。出错的单词会自动收入错题本。</p>

    <!-- 词书切换 -->
    <div class="tabs">
      <div class="tab" :class="{ active: book === 'cet6' }" @click="switchBook('cet6')">🎓 英语六级</div>
      <div class="tab" :class="{ active: book === 'kaoyan' }" @click="switchBook('kaoyan')">📚 考研词汇</div>
      <div class="spacer" style="flex:1"></div>
    </div>

    <!-- 模式选择 -->
    <div class="module-grid" style="margin-bottom:16px">
      <div class="card module-card" @click="startRandom">
        <div class="m-icon">🎲</div>
        <h3>随机测验</h3>
        <p>从词书中随机抽取 {{ count }} 个单词拼写，适合快速检验记忆。</p>
        <div class="m-meta">立即开始 →</div>
      </div>
      <div class="card module-card" @click="startUnit">
        <div class="m-icon">📝</div>
        <h3>按单元学习</h3>
        <p>按单元顺序推进，每个单元 {{ wordsPerUnit }} 词，稳扎稳打。</p>
        <div class="m-meta">选择单元 →</div>
      </div>
    </div>

    <!-- 单元列表 -->
    <div v-if="mode === 'unit'">
      <h3 style="font-size:15px;margin-bottom:12px">选择单元（{{ meta[book]?.units?.length || 0 }} 个单元）</h3>
      <div style="display:grid;grid-template-columns:repeat(auto-fill,minmax(150px,1fr));gap:10px">
        <div
          v-for="u in meta[book]?.units || []"
          :key="u"
          class="list-item"
          style="margin-bottom:0;justify-content:center"
          @click="startSpecificUnit(u)"
        >
          <div style="text-align:center">
            <div style="font-weight:600">Unit {{ u }}</div>
            <div style="font-size:12px;color:var(--text-secondary);margin-top:2px">
              第 {{ (u - 1) * wordsPerUnit + 1 }} - {{ u * wordsPerUnit }} 词
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="mode === 'random'" class="card">
      <div style="display:flex;gap:12px;align-items:center;flex-wrap:wrap">
        <span style="font-size:14px">每轮单词数：</span>
        <select v-model.number="count" style="width:90px">
          <option :value="5">5 个</option>
          <option :value="10">10 个</option>
          <option :value="20">20 个</option>
          <option :value="30">30 个</option>
        </select>
        <button class="btn-primary" @click="startRandomNow">开始练习</button>
        <span style="font-size:12px;color:var(--text-secondary)">提示：Esc 退出，Backspace 可删除重输</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../api'

const router = useRouter()
const book = ref('cet6')
const mode = ref('') // '' | 'random' | 'unit'
const count = ref(10)
const wordsPerUnit = ref(25)
const meta = reactive({})

function switchBook(b) {
  book.value = b
  mode.value = ''
}

function startRandom() {
  mode.value = 'random'
}

function startUnit() {
  mode.value = 'unit'
}

async function startRandomNow() {
  const res = await api.randomWords(book.value, count.value)
  if (!res.ok) return
  sessionStorage.setItem('typing_words', JSON.stringify({ book: book.value, words: res.data }))
  router.push({
    path: '/typing/word',
    query: { book: book.value, count: count.value }
  })
}

async function startSpecificUnit(u) {
  const res = await api.words({ book: book.value, unit: u, size: wordsPerUnit.value })
  if (!res.ok) return
  // 分页接口返回 { list, total }，需取出 list
  const list = Array.isArray(res.data) ? res.data : (res.data?.list || [])
  if (list.length === 0) return
  sessionStorage.setItem('typing_words', JSON.stringify({ book: book.value, unit: u, words: list }))
  router.push({
    path: '/typing/word',
    query: { book: book.value, unit: u }
  })
}

onMounted(async () => {
  const res = await api.wordMeta()
  if (res.ok) Object.assign(meta, res.data)
})
</script>
