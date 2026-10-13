<template>
  <div>
    <!-- 顶栏：标题 + 实时统计 -->
    <div class="typing-head">
      <div>
        <h2>{{ title }}</h2>
        <div class="meta">{{ subtitle }}</div>
      </div>
      <div class="live-stats" v-if="!finished">
        <div class="live-stat">
          <div class="v">{{ liveWpm }}</div>
          <div class="k">WPM 速度</div>
        </div>
        <div class="live-stat">
          <div class="v">{{ liveAccuracy }}%</div>
          <div class="k">正确率</div>
        </div>
        <div class="live-stat">
          <div class="v">{{ formatTime(elapsed) }}</div>
          <div class="k">用时</div>
        </div>
      </div>
    </div>

    <!-- 进度条 -->
    <div class="progress-track" v-if="!finished">
      <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
    </div>

    <!-- 代码模式 -->
    <div v-if="mode === 'code' && !finished" class="code-panel">
      <div v-for="(line, li) in lines" :key="li">
        <span
          v-for="c in line"
          :key="c.idx"
          class="char"
          :class="charClass(c)"
        >{{ c.ch === ' ' ? '\u00A0' : c.ch }}</span>
      </div>
    </div>

    <!-- 单词模式 -->
    <div v-if="mode === 'word' && !finished" class="word-panel">
      <div class="w-translation">{{ showTranslation ? currentWord?.translation : '（释义已隐藏）' }}</div>
      <div class="w-phonetic">{{ currentWord?.phonetic || '' }}</div>
      <div v-if="showTranslation && currentWord?.root" class="w-root">
        🌱 {{ currentWord.root }}
      </div>
      <div class="w-target">
        <span
          v-for="(ch, i) in currentWordChars"
          :key="i"
          class="char"
          :class="wordCharClass(i)"
        >{{ ch === ' ' ? '\u00A0' : ch }}</span>
      </div>
      <div class="w-hint">看释义拼写单词 · Backspace 可修正 · Esc 退出</div>
      <div class="word-progress">
        <i
          v-for="(w, i) in words"
          :key="i"
          :class="{ done: i < currentWordIdx, current: i === currentWordIdx, error: wordStatus[i] === 'error' }"
        ></i>
      </div>
      <div style="margin-top:14px">
        <label style="font-size:12px;color:var(--text-secondary);cursor:pointer">
          <input type="checkbox" v-model="showTranslation" style="width:auto;margin-right:4px" />
          显示中文释义
        </label>
      </div>
    </div>

    <div v-if="!finished" class="typing-tip">
      {{ mode === 'code' ? '灰色字符待输入 · 输错会标红，输入正确后继续 · 支持退格修正' : '' }}
    </div>

    <!-- 成绩卡片 -->
    <div v-if="finished" class="card result-card">
      <div class="result-grade" :class="result.grade">{{ result.grade }}</div>
      <h2>{{ result.gradeTitle }}</h2>
      <div class="result-grid">
        <div class="cell">
          <div class="v">{{ result.wpm }}</div>
          <div class="k">WPM 速度</div>
        </div>
        <div class="cell">
          <div class="v">{{ result.cpm }}</div>
          <div class="k">CPM 字符/分</div>
        </div>
        <div class="cell">
          <div class="v">{{ result.accuracy }}%</div>
          <div class="k">正确率</div>
        </div>
      </div>
      <div class="result-grid" style="grid-template-columns: repeat(2, 1fr)">
        <div class="cell">
          <div class="v">{{ result.durationSec }}s</div>
          <div class="k">用时</div>
        </div>
        <div class="cell">
          <div class="v">{{ result.errorChars }}</div>
          <div class="k">错误次数</div>
        </div>
      </div>
      <div class="result-comment">{{ result.comment }}</div>
      <div class="result-badges">
        <span v-if="result.newBestWpm" class="tag">🎉 刷新个人最高速</span>
        <span v-if="result.newMistakes > 0" class="tag">📕 {{ result.newMistakes }} 个新错题已收录</span>
      </div>
      <div class="result-actions">
        <button class="btn-primary" @click="restart">再来一次</button>
        <button class="btn-ghost" @click="goBack">返回</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, onBeforeUnmount, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../api'

const route = useRoute()
const router = useRouter()

/* ================= 状态 ================= */
const mode = ref('code') // code | word
const title = ref('打字练习')
const subtitle = ref('')
const sessionId = ref(null)
const subject = ref('')
const finished = ref(false)
const result = reactive({})
const startTime = ref(Date.now())
const elapsed = ref(0)
const timer = ref(null)

// 代码模式
const lines = ref([]) // [[{idx, ch, status, tokenCls}]]
const inputIdx = ref(0)
const flatChars = ref([])

// 单词模式
const words = ref([])
const currentWordIdx = ref(0)
const wordInput = ref('')
const wordStatus = ref([]) // 每个词: '' | 'error' | 'done'
const showTranslation = ref(true)
let mistakeMode = null // 错题重练模式：{mistakeId}

const errors = ref([]) // [{expected, actual, position, refId, translation}]

/* ================= 代码分词器 ================= */
const JAVA_KEYWORDS = new Set(['public', 'private', 'protected', 'class', 'interface', 'extends', 'implements',
  'static', 'final', 'void', 'int', 'long', 'double', 'float', 'char', 'boolean', 'byte', 'short',
  'if', 'else', 'for', 'while', 'do', 'switch', 'case', 'default', 'break', 'continue', 'return',
  'new', 'this', 'super', 'try', 'catch', 'finally', 'throw', 'throws', 'import', 'package',
  'abstract', 'synchronized', 'volatile', 'transient', 'native', 'enum', 'record', 'var', 'true', 'false', 'null',
  'instanceof', 'String', 'System', 'Math'])
const PY_KEYWORDS = new Set(['def', 'class', 'if', 'elif', 'else', 'for', 'while', 'break', 'continue',
  'return', 'import', 'from', 'as', 'with', 'try', 'except', 'finally', 'raise', 'pass', 'lambda',
  'and', 'or', 'not', 'in', 'is', 'None', 'True', 'False', 'global', 'nonlocal', 'yield', 'assert',
  'async', 'await', 'print', 'len', 'range', 'self', 'sum', 'max', 'min', 'int', 'str', 'float', 'list', 'dict', 'set'])

function tokenizeLine(line, lang) {
  const kw = lang === 'python' ? PY_KEYWORDS : JAVA_KEYWORDS
  const commentSym = lang === 'python' ? '#' : '//'
  const tokens = []
  let i = 0
  while (i < line.length) {
    const ch = line[i]
    if (line.startsWith(commentSym, i)) {
      tokens.push({ text: line.slice(i), cls: 'tok-com' })
      break
    }
    if (ch === '"' || ch === "'") {
      let j = i + 1
      while (j < line.length && line[j] !== ch) {
        if (line[j] === '\\') j++
        j++
      }
      j = Math.min(j + 1, line.length)
      tokens.push({ text: line.slice(i, j), cls: 'tok-str' })
      i = j
      continue
    }
    if (/[0-9]/.test(ch)) {
      let j = i
      while (j < line.length && /[0-9a-fA-FxX._]/.test(line[j])) j++
      tokens.push({ text: line.slice(i, j), cls: 'tok-num' })
      i = j
      continue
    }
    if (/[a-zA-Z_]/.test(ch)) {
      let j = i
      while (j < line.length && /[a-zA-Z0-9_]/.test(line[j])) j++
      const w = line.slice(i, j)
      tokens.push({ text: w, cls: kw.has(w) ? 'tok-kw' : null })
      i = j
      continue
    }
    tokens.push({ text: ch, cls: null })
    i++
  }
  return tokens
}

function buildLines(code, lang) {
  let idx = 0
  const out = []
  for (const line of code.split('\n')) {
    const chars = []
    for (const token of tokenizeLine(line, lang)) {
      for (const ch of token.text) {
        chars.push({ idx: idx++, ch, status: 'pending', tokenCls: token.cls })
      }
    }
    out.push(chars)
  }
  return out
}

/* ================= 计算属性 ================= */
const totalChars = computed(() => {
  if (mode.value === 'code') return flatChars.value.length
  return words.value.reduce((s, w) => s + w.word.length, 0)
})

const doneCount = computed(() => {
  if (mode.value === 'code') return inputIdx.value
  const done = words.value.slice(0, currentWordIdx.value).reduce((s, w) => s + w.word.length, 0)
  return done + wordInput.value.length
})

const correctCount = computed(() => {
  if (mode.value === 'code') {
    return flatChars.value.slice(0, inputIdx.value).filter(c => c.status !== 'error').length
  }
  let correct = words.value.slice(0, currentWordIdx.value).reduce((s, w) => s + w.word.length, 0)
  const cur = currentWord.value
  if (cur) {
    for (let i = 0; i < wordInput.value.length; i++) {
      if (wordInput.value[i] === cur.word[i]) correct++
    }
  }
  return correct
})

const liveWpm = computed(() => {
  const minutes = elapsed.value / 60
  if (minutes <= 0) return 0
  return Math.round(correctCount.value / 5 / minutes)
})

const liveAccuracy = computed(() => {
  const total = doneCount.value
  if (total === 0) return 100
  return Math.round((total - errors.value.length) / total * 1000) / 10
})

const progressPercent = computed(() => {
  return totalChars.value === 0 ? 0 : Math.round(doneCount.value / totalChars.value * 100)
})

const currentWord = computed(() => words.value[currentWordIdx.value] || null)

const currentWordChars = computed(() => currentWord.value ? currentWord.value.word.split('') : [])

/* ================= 渲染 class ================= */
function charClass(c) {
  const cls = ['char', c.status]
  if (c.idx === inputIdx.value) cls.push('current')
  if (c.status === 'pending' && c.tokenCls) cls.push(c.tokenCls)
  return cls
}

function wordCharClass(i) {
  const ch = wordInput.value[i]
  const cls = ['char']
  if (ch === undefined) {
    cls.push(i === wordInput.value.length ? 'current' : 'pending')
  } else if (ch === currentWordChars.value[i]) {
    cls.push('done')
  } else {
    cls.push('error')
  }
  return cls
}

/* ================= 输入处理 ================= */
function onKeydown(e) {
  if (finished.value) return
  if (e.key === 'Escape') {
    goBack()
    return
  }
  if (e.key === 'Backspace') {
    e.preventDefault()
    if (mode.value === 'code') {
      if (inputIdx.value > 0) {
        inputIdx.value--
        const c = flatChars.value[inputIdx.value]
        c.status = 'pending'
        const pos = errors.value.findIndex(er => er.position === inputIdx.value)
        if (pos >= 0) errors.value.splice(pos, 1)
      }
    } else {
      wordInput.value = wordInput.value.slice(0, -1)
    }
    return
  }
  // 只处理单个可打印字符
  if (e.key.length !== 1) return
  e.preventDefault()

  if (mode.value === 'code') {
    const c = flatChars.value[inputIdx.value]
    if (!c) return
    if (e.key === c.ch) {
      c.status = 'done'
      inputIdx.value++
      if (inputIdx.value >= flatChars.value.length) {
        finishPractice()
      }
    } else {
      c.status = 'error'
      errors.value.push({
        expected: c.ch,
        actual: e.key,
        position: inputIdx.value,
        refId: null,
        translation: null
      })
    }
  } else {
    const cur = currentWord.value
    if (!cur) return
    if (wordInput.value.length >= cur.word.length) return
    const expected = cur.word[wordInput.value.length]
    if (e.key !== expected) {
      errors.value.push({
        expected: cur.word,
        actual: wordInput.value + e.key,
        position: currentWordIdx.value,
        refId: cur.id,
        translation: cur.translation
      })
    }
    wordInput.value += e.key
    if (wordInput.value.length === cur.word.length) {
      // 该词完成：判定对错
      const hadError = errors.value.some(er => er.position === currentWordIdx.value)
      wordStatus.value[currentWordIdx.value] = hadError ? 'error' : 'done'
      if (hadError && mistakeMode && !errors.value.some(er => er.refId === cur.id)) {
        // 错题重练出错：保留记录
      }
      currentWordIdx.value++
      wordInput.value = ''
      if (currentWordIdx.value >= words.value.length) {
        finishPractice()
      }
    }
  }
}

/* ================= 生命周期 ================= */
function formatTime(sec) {
  const m = Math.floor(sec / 60)
  const s = sec % 60
  return `${m}:${String(s).padStart(2, '0')}`
}

function goBack() {
  if (!finished.value && sessionId.value) {
    api.abandonSession(sessionId.value)
  }
  if (mode.value === 'code') {
    router.push('/code')
  } else if (mistakeMode) {
    router.push('/mistakes')
  } else {
    router.push('/word')
  }
}

async function finishPractice() {
  if (finished.value) return
  finished.value = true
  clearInterval(timer.value)

  const durationSec = Math.max(1, Math.round((Date.now() - startTime.value) / 1000))
  const total = totalChars.value
  const wpm = Math.round((total / 5) / (durationSec / 60))
  const cpm = Math.round(total / (durationSec / 60))
  const errorCount = mode.value === 'code'
    ? errors.value.length
    : errors.value.filter((er, i, arr) => arr.findIndex(x => x.refId === er.refId) === i).length
  const accuracy = total === 0 ? 0 : Math.max(0, Math.round((total - errorCount) / total * 1000) / 10)

  let grade = 'D'
  if (accuracy >= 80) {
    if (wpm >= 80 && accuracy >= 98) grade = 'S'
    else if (wpm >= 60 && accuracy >= 95) grade = 'A'
    else if (wpm >= 40 && accuracy >= 90) grade = 'B'
    else grade = 'C'
  }

  const gradeTitles = { S: '行云流水！', A: '相当出色！', B: '稳定进步！', C: '继续加油！', D: '先求稳再提速' }

  Object.assign(result, {
    grade,
    gradeTitle: gradeTitles[grade],
    wpm,
    cpm,
    accuracy,
    durationSec,
    errorChars: errorCount,
    comment: ''
  })

  // 提交成绩
  const res = await api.finishSession(sessionId.value, {
    durationSec,
    totalChars: total,
    errors: errors.value
  })
  if (res.ok) {
    result.newBestWpm = res.data.newBestWpm
    result.newMistakes = res.data.newMistakes
    result.comment = res.data.comment
  }

  // 错题重练通过：没有错误时标记
  if (mistakeMode && errors.value.length === 0) {
    await api.mistakePracticed(mistakeMode.mistakeId)
  }
}

function restart() {
  if (mode.value === 'code') {
    // 重置代码状态
    for (const c of flatChars.value) c.status = 'pending'
    inputIdx.value = 0
  } else {
    for (let i = 0; i < wordStatus.value.length; i++) wordStatus.value[i] = ''
    currentWordIdx.value = 0
    wordInput.value = ''
  }
  errors.value = []
  finished.value = false
  startTime.value = Date.now()
  elapsed.value = 0
  Object.keys(result).forEach(k => delete result[k])
  startTimer()
}

function startTimer() {
  timer.value = setInterval(() => {
    elapsed.value = Math.round((Date.now() - startTime.value) / 1000)
  }, 1000)
}

onMounted(async () => {
  // 先注册键盘监听：内容加载期间按键不丢失
  // （此时 flatChars/words 为空，onKeydown 内部会安全忽略，不会误记错题）
  window.addEventListener('keydown', onKeydown)

  // 1. 判断模式并加载内容
  if (route.name === 'typing-code') {
    mode.value = 'code'
    const snippetId = Number(route.params.id)
    const lang = route.query.lang || 'java'
    subject.value = lang
    const res = await api.request(`/api/content/snippets/${snippetId}`)
    if (!res.ok) {
      alert('代码片段加载失败')
      router.push('/code')
      return
    }
    title.value = res.data.title
    subtitle.value = `${lang === 'java' ? 'Java' : 'Python'} · ${res.data.category} · ${res.data.charCount} 字符`
    lines.value = buildLines(res.data.code, lang)
    flatChars.value = lines.value.flat()
    const startRes = await api.startSession('code', snippetId, res.data.title, lang)
    if (startRes.ok) sessionId.value = startRes.data
  } else if (route.name === 'typing-mistake') {
    // 错题重练：数据来自 MistakesView 传入
    mode.value = 'word'
    mistakeMode = { mistakeId: Number(route.params.id) }
    let data = null
    try {
      data = JSON.parse(sessionStorage.getItem('typing_mistake') || 'null')
    } catch { /* ignore */ }
    if (!data || Number(data.mistakeId) !== Number(route.params.id)) {
      alert('错题数据已失效，请从错题本重新进入')
      router.push('/mistakes')
      return
    }
    subject.value = data.book
    words.value = [data]
    wordStatus.value = ['']
    title.value = `错题重练：${data.word}`
    subtitle.value = `释义：${data.translation}`
    showTranslation.value = true
    const startRes = await api.startSession('word', data.id, data.word, data.book)
    if (startRes.ok) sessionId.value = startRes.data
  } else {
    // 词汇练习
    mode.value = 'word'
    subject.value = route.query.book || 'cet6'
    const unitParam = route.query.unit ? Number(route.query.unit) : null
    let data = null
    try {
      data = JSON.parse(sessionStorage.getItem('typing_words') || 'null')
    } catch { /* ignore */ }
    // session 数据失效判定：书不同、或单元不匹配、或词表不是数组/为空
    const stale = !data
      || data.book !== subject.value
      || (unitParam !== null && Number(data.unit) !== unitParam)
      || !Array.isArray(data.words)
      || data.words.length === 0
    if (stale) {
      const res = unitParam !== null
        ? await api.words({ book: subject.value, unit: unitParam, size: 25 })
        : await api.randomWords(subject.value, Number(route.query.count) || 10)
      if (res.ok) {
        const list = Array.isArray(res.data) ? res.data : (res.data?.list || [])
        data = { book: subject.value, unit: unitParam, words: list }
      }
    }
    if (!data || !Array.isArray(data.words) || data.words.length === 0) {
      alert('词汇数据加载失败')
      router.push('/word')
      return
    }
    words.value = data.words
    wordStatus.value = data.words.map(() => '')
    title.value = unitParam !== null
      ? `${subject.value === 'cet6' ? '六级' : '考研'}词汇 · Unit ${unitParam}`
      : `${subject.value === 'cet6' ? '六级' : '考研'}词汇 · 随机 ${data.words.length} 词`
    subtitle.value = `共 ${data.words.length} 个单词 · 看释义拼写`
    const startRes = await api.startSession('word', data.words[0].id, title.value, subject.value)
    if (startRes.ok) sessionId.value = startRes.data
  }

  startTimer()
})

onBeforeUnmount(() => {
  clearInterval(timer.value)
  window.removeEventListener('keydown', onKeydown)
  if (!finished.value && sessionId.value) {
    api.abandonSession(sessionId.value)
  }
})
</script>
