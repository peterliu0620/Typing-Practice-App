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
          <div class="v">{{ isCpmMode ? liveCpm : liveWpm }}</div>
          <div class="k">{{ isCpmMode ? 'CPM 字/分' : 'WPM 速度' }}</div>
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

    <!-- 代码模式（整段抄写 / 代码补全）与中文模式（整篇文章照打） -->
    <div v-if="(mode === 'code' || mode === 'chinese') && !finished" class="code-panel" :class="{ 'chinese-panel': mode === 'chinese' }">
      <div v-for="(line, li) in lines" :key="li">
        <span
          v-for="c in line"
          :key="c.idx"
          class="char"
          :class="charClass(c)"
        >{{ c.ch === ' ' ? '\u00A0' : c.ch }}</span>
      </div>
      <div v-if="isCloze" class="cloze-tip">
        🧩 灰色为提示骨架，只需输入 <b>{{ clozeBlankCount }}</b> 个高亮片段
      </div>
    </div>

    <!-- 符号专项 -->
    <div v-if="mode === 'symbol' && !finished" class="symbol-panel-wrapper">
      <div class="symbol-panel card">
        <div class="sp-hint">
          第 {{ symbolIdx + 1 }} / {{ symbolList.length }} 组
          <template v-if="currentSymbol?.hint"> · 提示：{{ currentSymbol.hint }}</template>
        </div>
        <div class="sp-target">
          <span
            v-for="(c, i) in currentSymbolChars"
            :key="i"
            class="char"
            :class="symbolCharClass(i)"
          >{{ c === ' ' ? '\u00A0' : c }}</span>
        </div>
        <div class="sp-progress">
          <i
            v-for="(s, i) in symbolList"
            :key="i"
            :class="{ done: i < symbolIdx, current: i === symbolIdx, error: symbolStatus[i] === 'error' }"
          ></i>
        </div>
      </div>
    </div>

    <!-- 单词模式 -->
    <div v-if="mode === 'word' && !finished" class="word-panel">      <div class="w-translation">{{ showTranslation ? currentWord?.translation : '（释义已隐藏）' }}</div>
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

    <!-- 常用字模式（看拼音 + 组词，输入汉字） -->
    <div v-if="mode === 'char' && !finished" class="char-panel">
      <div class="cp-pinyin">{{ currentChar?.pinyin || '' }}</div>
      <div class="cp-word">组词：{{ currentChar?.word || '' }}</div>
      <div class="cp-target">
        <span
          v-for="(ch, i) in currentCharChars"
          :key="i"
          class="char cp-char"
          :class="charCharClass(i)"
        >{{ ch === ' ' ? '\u00A0' : ch }}</span>
      </div>
      <div class="cp-hint">看拼音与组词输入汉字 · 用中文输入法直接打字 · Backspace 可修正 · Esc 退出</div>
      <div class="word-progress">
        <i
          v-for="(c, i) in chars"
          :key="i"
          :class="{ done: i < charIdx, current: i === charIdx, error: charStatus[i] === 'error' }"
        ></i>
      </div>
    </div>

    <div v-if="!finished" class="typing-tip">
      {{ mode === 'code' ? '灰色字符待输入 · 注释只作参考不用敲 · 输错会标红 · 退格可修正 · 括号/引号自动补全 · Tab 补全本行缩进' : (mode === 'chinese' ? '逐字照打 · 中文标点同样要输入 · 输错会标红 · 退格可修正 · 用中文输入法直接打字，速度按 CPM（字/分）计算' : (mode === 'char' ? '看拼音与组词输入汉字 · 输错会标红 · 退格可修正 · 速度按 CPM（字/分）计算' : '')) }}
      <label v-if="mode !== 'chinese' && mode !== 'char'" class="lenient-toggle" title="开启后，目标字符是大写字母时输入小写也算对，适合先熟悉代码结构；关闭则严格区分大小写">
        <input type="checkbox" v-model="capsLenient" />
        忽略大小写（小写可代大写）
      </label>
    </div>

    <!-- 成绩卡片 -->
    <div v-if="finished" class="card result-card">
      <div class="result-grade" :class="result.grade">{{ result.grade }}</div>
      <h2>{{ result.gradeTitle }}</h2>
      <div class="result-grid">
        <div class="cell">
          <div class="v">{{ isCpmMode ? result.cpm : result.wpm }}</div>
          <div class="k">{{ isCpmMode ? 'CPM 字/分' : 'WPM 速度' }}</div>
        </div>
        <div class="cell" v-if="!isCpmMode">
          <div class="v">{{ result.cpm }}</div>
          <div class="k">CPM 字符/分</div>
        </div>
        <div class="cell" v-else>
          <div class="v">{{ result.totalChars }}</div>
          <div class="k">总字数</div>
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

    <!-- 隐藏输入框：承接键盘输入，使中文输入法（IME）也可正常输入 -->
    <input
      ref="hiddenInput"
      class="hidden-input"
      type="text"
      autocomplete="off"
      autocapitalize="off"
      autocorrect="off"
      spellcheck="false"
      @input="onInput"
      @compositionend="onCompositionEnd"
      @paste.prevent
    />
  </div>
</template>

<script setup>
import { computed, onMounted, onBeforeUnmount, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../api'

const route = useRoute()
const router = useRouter()

/* ================= 状态 ================= */
const mode = ref('code') // code | word | symbol | chinese | char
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
const lines = ref([]) // [[{idx, ch, status, tokenCls, locked}]]
const inputIdx = ref(0)
const flatChars = ref([])

// 代码补全模式（cloze）
const isCloze = ref(false)
const clozeBlankCount = ref(0)

// 符号专项模式
const symbolList = ref([])
const symbolIdx = ref(0)
const symbolInput = ref('')
const symbolStatus = ref([]) // '' | 'error' | 'done'

// 单词模式
const words = ref([])
const currentWordIdx = ref(0)
const wordInput = ref('')
const wordStatus = ref([]) // 每个词: '' | 'error' | 'done'
const showTranslation = ref(true)
let mistakeMode = null // 错题重练模式：{mistakeId}

// 常用字模式
const chars = ref([]) // [{id, ch, pinyin, word}]
const charIdx = ref(0)
const charInput = ref('')
const charStatus = ref([]) // 每个字: '' | 'error' | 'done'

const errors = ref([]) // [{expected, actual, position, refId, translation}]

// 隐藏输入框：所有按键输入（含中文 IME 合成）都经它进入 input 事件
const hiddenInput = ref(null)
// 需要阻止默认行为的导航/功能键（避免滚动页面等副作用）
const NAV_KEYS = new Set(['ArrowUp', 'ArrowDown', 'ArrowLeft', 'ArrowRight', 'Enter', 'PageUp', 'PageDown', 'Home', 'End'])
// 上一次中文合成结束的时间戳，用于跳过 compositionend 之后重复派发的 input 事件
let lastComposeAt = 0

// 忽略大小写（宽松模式）：目标是大写字母时，输入小写也算对。
// 代码里大写零散（public/class/String/System…），Shift 按累了可开；默认关，严格练大小写。
const capsLenient = ref(false)
try {
  capsLenient.value = localStorage.getItem('typing_caps_lenient') === '1'
} catch { /* 隐私模式等场景下忽略 */ }
watch(capsLenient, v => {
  try { localStorage.setItem('typing_caps_lenient', v ? '1' : '0') } catch { /* ignore */ }
})

/** 字符匹配：严格模式要求完全一致；宽松模式下字母忽略大小写 */
function charMatch(ch, expected) {
  if (ch === expected) return true
  if (!capsLenient.value || ch === undefined) return false
  return /[a-zA-Z]/.test(expected) && ch.toLowerCase() === expected.toLowerCase()
}

/* ================= 代码分词器 ================= */
const CHINESE_CAT_NAMES = { poetry: '古诗词', quote: '名言警句', classic: '经典古文', prose: '散文名篇' }
function chineseCatName(c) {
  return CHINESE_CAT_NAMES[c] || c
}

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
  // 中文文本：无关键字 / 注释 / 字符串等高亮规则，逐字平铺即可
  if (lang === 'chinese') {
    return [{ text: line, cls: null }]
  }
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

/**
 * 由原始代码构造行（整段抄写模式）。
 * 注释（// 或 # 开头的说明文字）只作灰显展示：标记为 locked，
 * 不参与输入——初学者照着注释读代码，但不用把中文注释敲出来。
 */
function buildLines(code, lang) {
  let idx = 0
  const out = []
  for (const line of code.split('\n')) {
    const chars = []
    for (const token of tokenizeLine(line, lang)) {
      const isComment = token.cls === 'tok-com'
      for (const ch of token.text) {
        chars.push({
          idx: idx++,
          ch,
          status: isComment ? 'locked' : 'pending',
          tokenCls: token.cls,
          locked: isComment
        })
      }
    }
    out.push(chars)
  }
  return out
}

/**
 * 由代码补全片段构造行。
 * visible 片段标记为 locked（只作灰显提示，不参与输入），
 * blank 片段正常参与输入。
 */
function buildLinesFromSegments(segments, lang) {
  let idx = 0
  const out = []
  let cur = []
  let blankCount = 0
  const pushText = (text, locked) => {
    for (const ch of text) {
      if (ch === '\n') {
        out.push(cur)
        cur = []
        continue
      }
      cur.push({
        idx: idx++,
        ch,
        status: locked ? 'locked' : 'pending',
        tokenCls: null,
        locked
      })
      if (!locked) blankCount++
    }
  }
  for (const seg of segments) {
    if (seg.type === 'visible') pushText(seg.text, true)
    else pushText(seg.text, false)
  }
  out.push(cur)
  return { lines: out, blankCount }
}

/* ================= 计算属性 ================= */
/** 是否按 CPM（字/分）计分：中文文章与常用字模式 */
const isCpmMode = computed(() => mode.value === 'chinese' || mode.value === 'char')

const totalChars = computed(() => {
  if (mode.value === 'code') {
    // 只统计需要输入的字符：注释与补全骨架只作展示，不计入成绩
    if (isCloze.value) return clozeBlankCount.value
    return flatChars.value.reduce((s, c) => (c.locked ? s : s + 1), 0)
  }
  if (mode.value === 'symbol') {
    return symbolList.value.reduce((s, x) => s + x.text.length, 0)
  }
  if (mode.value === 'chinese') {
    // 中文文章：逐字平铺，只统计待输入字符（注释类锁定字符不计）
    return flatChars.value.reduce((s, c) => (c.locked ? s : s + 1), 0)
  }
  if (mode.value === 'char') {
    return chars.value.length
  }
  return words.value.reduce((s, w) => s + w.word.length, 0)
})

const doneCount = computed(() => {
  if (mode.value === 'code') {
    // 光标前面可能隔着整段注释/骨架（锁定字符），只统计真正输入过的字符
    return flatChars.value.slice(0, inputIdx.value).filter(c => !c.locked).length
  }
  if (mode.value === 'symbol') {
    const done = symbolList.value.slice(0, symbolIdx.value).reduce((s, x) => s + x.text.length, 0)
    return done + symbolInput.value.length
  }
  if (mode.value === 'chinese') {
    return flatChars.value.slice(0, inputIdx.value).filter(c => !c.locked).length
  }
  if (mode.value === 'char') {
    return charIdx.value + charInput.value.length
  }
  const done = words.value.slice(0, currentWordIdx.value).reduce((s, w) => s + w.word.length, 0)
  return done + wordInput.value.length
})

const correctCount = computed(() => {
  if (mode.value === 'code') {
    return flatChars.value.slice(0, inputIdx.value).filter(c => c.status !== 'error' && c.status !== 'locked').length
  }
  if (mode.value === 'symbol') {
    let correct = symbolList.value.slice(0, symbolIdx.value).reduce((s, x) => s + x.text.length, 0)
    const cur = currentSymbol.value
    if (cur) {
      for (let i = 0; i < symbolInput.value.length; i++) {
        if (symbolInput.value[i] === cur.text[i]) correct++
      }
    }
    return correct
  }
  if (mode.value === 'chinese') {
    return flatChars.value.slice(0, inputIdx.value).filter(c => c.status !== 'error' && c.status !== 'locked').length
  }
  if (mode.value === 'char') {
    let correct = charIdx.value
    const cur = currentChar.value
    if (cur) {
      for (let i = 0; i < charInput.value.length; i++) {
        if (charInput.value[i] === cur.ch[i]) correct++
      }
    }
    return correct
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

/** 中文模式实时速度：字/分钟（CPM），比 WPM 折算更贴合汉字输入 */
const liveCpm = computed(() => {
  const minutes = elapsed.value / 60
  if (minutes <= 0) return 0
  return Math.round(correctCount.value / minutes)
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

const currentChar = computed(() => chars.value[charIdx.value] || null)

const currentCharChars = computed(() => currentChar.value ? currentChar.value.ch.split('') : [])

const currentSymbol = computed(() => symbolList.value[symbolIdx.value] || null)

const currentSymbolChars = computed(() => currentSymbol.value ? currentSymbol.value.text.split('') : [])

/* ================= 渲染 class ================= */
function charClass(c) {
  const cls = ['char', c.status]
  if (c.idx === inputIdx.value) cls.push('current')
  if (c.status === 'pending' && c.tokenCls) cls.push(c.tokenCls)
  return cls
}

/** 代码补全里，锁定字符用特殊样式（灰显骨架） */
function isLocked(c) {
  return c.locked === true
}

function wordCharClass(i) {
  const ch = wordInput.value[i]
  const cls = ['char']
  if (ch === undefined) {
    cls.push(i === wordInput.value.length ? 'current' : 'pending')
  } else if (charMatch(ch, currentWordChars.value[i])) {
    cls.push('done')
  } else {
    cls.push('error')
  }
  return cls
}

function symbolCharClass(i) {
  const ch = symbolInput.value[i]
  const cls = ['char']
  if (ch === undefined) {
    cls.push(i === symbolInput.value.length ? 'current' : 'pending')
  } else if (charMatch(ch, currentSymbolChars.value[i])) {
    cls.push('done')
  } else {
    cls.push('error')
  }
  return cls
}

/** 常用字模式的字符样式（目标为单个汉字） */
function charCharClass(i) {
  const ch = charInput.value[i]
  const cls = ['char']
  if (ch === undefined) {
    cls.push(i === charInput.value.length ? 'current' : 'pending')
  } else if (charMatch(ch, currentCharChars.value[i])) {
    cls.push('done')
  } else {
    cls.push('error')
  }
  return cls
}

/* ================= 输入处理 ================= */
function onKeydown(e) {
  if (finished.value) return
  // 中文输入法合成期间（打拼音/选词），按键交给 IME，不拦截
  if (e.isComposing) return
  if (e.key === 'Escape') {
    goBack()
    return
  }
  if (e.key === 'Tab') {
    // 代码模式：Tab 一键补全当前行剩余的前导缩进（对齐 IDE 的 Tab 缩进习惯）
    if (mode.value === 'code') {
      e.preventDefault()
      fillLineIndent()
    }
    return
  }
  if (e.key === 'Backspace') {
    e.preventDefault()
    if (mode.value === 'code' || mode.value === 'chinese') {
      if (inputIdx.value > 0) {
          // 向前回退：连续跳过锁定的展示字符（注释/补全骨架可能连续多个），
          // 落到上一个真正需要输入的字符上
          do {
            inputIdx.value--
          } while (inputIdx.value > 0 && flatChars.value[inputIdx.value]?.locked)
          const c = flatChars.value[inputIdx.value]
          if (c && !c.locked) {
            c.status = 'pending'
            const pos = errors.value.findIndex(er => er.position === inputIdx.value)
            if (pos >= 0) errors.value.splice(pos, 1)
          }
        }
      } else if (mode.value === 'char') {
      charInput.value = charInput.value.slice(0, -1)
    } else if (mode.value === 'symbol') {
      symbolInput.value = symbolInput.value.slice(0, -1)
    } else {
      wordInput.value = wordInput.value.slice(0, -1)
    }
    return
  }
  // 可打印字符不再在这里处理：放行进入隐藏输入框，由 input 事件统一捕获（支持中文 IME）
  // 这里只阻止会滚动页面或触发浏览器行为的导航键
  if (NAV_KEYS.has(e.key)) e.preventDefault()
}

/**
 * 处理一段输入文本：一次输入交上来的可能是一串字符，不只有一个字。
 *
 * 为什么需要它：用中文输入法打词组、打句子时（例如一次敲出"你好世界"），
 * 浏览器在 compositionend / input 事件里给的 e.data 是整串文本。
 * 如果把整串直接和一个目标字符比较，永远判错 —— 这就是"中文不能连打"的根因。
 * 这里按 Unicode 码点逐个拆开（for...of 不会把一个汉字拆成两半），
 * 再交给 handleChar 逐字处理，中文就能正常连打了。
 */
function handleText(text) {
  if (!text) return
  for (const ch of text) {
    handleChar(ch)
  }
}

/** 处理单个输入字符（可打印字符，含中文）——由 handleText 逐字调用 */
function handleChar(ch) {
  if (finished.value || !ch) return
  if (mode.value === 'code' || mode.value === 'chinese') {
    const c = flatChars.value[inputIdx.value]
    if (!c) return
    if (charMatch(ch, c.ch)) {
      c.status = 'done'
      inputIdx.value++
      autoClosePair(ch) // IDE 习惯：敲左括号/左引号，右半自动补全
      advanceOverLocked()
      if (inputIdx.value >= flatChars.value.length) {
        finishPractice()
      }
    } else {
      c.status = 'error'
      errors.value.push({
        expected: c.ch,
        actual: ch,
        position: inputIdx.value,
        refId: null,
        translation: null
      })
    }
  } else if (mode.value === 'symbol') {
    const cur = currentSymbol.value
    if (!cur) return
    if (symbolInput.value.length >= cur.text.length) return
    const expected = cur.text[symbolInput.value.length]
    if (!charMatch(ch, expected)) {
      errors.value.push({
        expected: cur.text,
        actual: symbolInput.value + ch,
        position: symbolIdx.value,
        refId: cur.id,
        translation: cur.hint || cur.text
      })
    }
    symbolInput.value += ch
    if (symbolInput.value.length === cur.text.length) {
      const hadError = errors.value.some(er => er.position === symbolIdx.value)
      symbolStatus.value[symbolIdx.value] = hadError ? 'error' : 'done'
      symbolIdx.value++
      symbolInput.value = ''
      if (symbolIdx.value >= symbolList.value.length) {
        finishPractice()
      }
    }
  } else if (mode.value === 'char') {
    // 常用字：目标为单个汉字，输入一个汉字即判定
    const cur = currentChar.value
    if (!cur) return
    if (charInput.value.length >= cur.ch.length) return
    if (!charMatch(ch, cur.ch[charInput.value.length])) {
      errors.value.push({
        expected: cur.ch,
        actual: charInput.value + ch,
        position: charIdx.value,
        refId: cur.id,
        translation: `${cur.pinyin} · ${cur.word}`
      })
    }
    charInput.value += ch
    if (charInput.value.length === cur.ch.length) {
      // 该字完成：判定对错
      const hadError = errors.value.some(er => er.position === charIdx.value)
      charStatus.value[charIdx.value] = hadError ? 'error' : 'done'
      charIdx.value++
      charInput.value = ''
      if (charIdx.value >= chars.value.length) {
        finishPractice()
      }
    }
  } else {
    const cur = currentWord.value
    if (!cur) return
    if (wordInput.value.length >= cur.word.length) return
    const expected = cur.word[wordInput.value.length]
    if (!charMatch(ch, expected)) {
      errors.value.push({
        expected: cur.word,
        actual: wordInput.value + ch,
        position: currentWordIdx.value,
        refId: cur.id,
        translation: cur.translation
      })
    }
    wordInput.value += ch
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

/** 隐藏输入框的 input 事件：普通字符在这里捕获；中文候选确认后浏览器也会派发一次 input */
function onInput(e) {
  // 合成过程中（打拼音）不处理
  if (e.isComposing) return
  const text = e.data
  e.target.value = ''
  // compositionend 刚刚处理过同一次输入，跳过重复派发
  if (Date.now() - lastComposeAt < 50) return
  handleText(text)
}

/** 中文合成结束：取最终上屏的文字（可能是一串）并逐字处理 */
function onCompositionEnd(e) {
  lastComposeAt = Date.now()
  const text = e.data
  e.target.value = ''
  handleText(text)
}

/** 让隐藏输入框保持聚焦，保证按键不丢失 */
function focusHiddenInput() {
  hiddenInput.value?.focus()
}

/** 输入指针越过锁定的骨架字符，让光标直接落到下一个可输入位置 */
function advanceOverLocked() {
  while (inputIdx.value < flatChars.value.length && flatChars.value[inputIdx.value]?.locked) {
    inputIdx.value++
  }
}

/* ================= 自动补全 / Tab 快捷键（模拟 IDE 习惯） ================= */
const AUTO_PAIRS = { '(': ')', '[': ']', '{': '}', '"': '"', "'": "'", '<': '>' }

/**
 * 敲出左符号后，若目标文本紧接着就是配对的右符号，自动补全（模拟 IDE）。
 * 自动补全的字符标记为 'auto'：计入完成数与正确数，无需再敲，退格可撤销。
 */
function autoClosePair(opener) {
  const closer = AUTO_PAIRS[opener]
  if (!closer) return
  while (inputIdx.value < flatChars.value.length) {
    const n = flatChars.value[inputIdx.value]
    if (!n || n.locked || n.ch !== closer) break
    n.status = 'auto'
    inputIdx.value++
  }
}

/** 定位光标所在行，及该行在 flatChars 中的起始下标 */
function locateCurrentLine() {
  let start = 0
  for (const ln of lines.value) {
    const end = start + ln.length
    if (inputIdx.value < end) return { line: ln, start }
    start = end
  }
  // 光标在文末：取最后一行
  const last = lines.value[lines.value.length - 1] || []
  return { line: last, start }
}

/**
 * Tab：补全当前行还剩余的前导缩进（光标须位于本行行首空白区内）。
 * 像 IDE 里按 Tab 补缩进一样，剩余空格一键完成，标记为 'auto'。
 */
function fillLineIndent() {
  const { line, start } = locateCurrentLine()
  let firstNonSpace = 0
  while (firstNonSpace < line.length && (line[firstNonSpace].ch === ' ' || line[firstNonSpace].ch === '\t')) {
    firstNonSpace++
  }
  const cursorInLine = inputIdx.value - start
  if (cursorInLine >= firstNonSpace) return // 不在前导缩进区，Tab 不处理
  for (let k = cursorInLine; k < firstNonSpace; k++) {
    if (!line[k].locked) line[k].status = 'auto'
  }
  inputIdx.value = start + firstNonSpace
  advanceOverLocked()
  if (inputIdx.value >= flatChars.value.length) {
    finishPractice()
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
  if (mode.value === 'code' || mode.value === 'symbol') {
    router.push('/code')
  } else if (mistakeMode) {
    router.push('/mistakes')
  } else if (mode.value === 'chinese' || mode.value === 'char') {
    router.push('/chinese')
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
  const errorCount = (mode.value === 'code' || mode.value === 'chinese')
    ? errors.value.length
    : errors.value.filter((er, i, arr) => arr.findIndex(x => x.refId === er.refId) === i).length
  const accuracy = total === 0 ? 0 : Math.max(0, Math.round((total - errorCount) / total * 1000) / 10)

  let grade = 'D'
  if (accuracy >= 80) {
    if (isCpmMode.value) {
      // 中文（文章/常用字）按 CPM（字/分）评定：普通用户 40~60 字/分，100 字/分即高手
      if (cpm >= 100 && accuracy >= 98) grade = 'S'
      else if (cpm >= 70 && accuracy >= 95) grade = 'A'
      else if (cpm >= 45 && accuracy >= 90) grade = 'B'
      else grade = 'C'
    } else {
      if (wpm >= 80 && accuracy >= 98) grade = 'S'
      else if (wpm >= 60 && accuracy >= 95) grade = 'A'
      else if (wpm >= 40 && accuracy >= 90) grade = 'B'
      else grade = 'C'
    }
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
    totalChars: total,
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
  if (mode.value === 'code' || mode.value === 'chinese') {
    // 重置字符状态（locked 骨架字符保持锁定）
    for (const c of flatChars.value) c.status = c.locked ? 'locked' : 'pending'
    inputIdx.value = 0
    advanceOverLocked()
  } else if (mode.value === 'symbol') {
    for (let i = 0; i < symbolStatus.value.length; i++) symbolStatus.value[i] = ''
    symbolIdx.value = 0
    symbolInput.value = ''
  } else if (mode.value === 'char') {
    for (let i = 0; i < charStatus.value.length; i++) charStatus.value[i] = ''
    charIdx.value = 0
    charInput.value = ''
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
  // 先清理已有定时器，避免「再来一次」重复开启间隔导致泄漏
  if (timer.value) clearInterval(timer.value)
  timer.value = setInterval(() => {
    elapsed.value = Math.round((Date.now() - startTime.value) / 1000)
  }, 1000)
}

onMounted(async () => {
  // 先注册键盘监听：内容加载期间按键不丢失
  // （此时 flatChars/words 为空，onKeydown 内部会安全忽略，不会误记错题）
  window.addEventListener('keydown', onKeydown)
  // 聚焦隐藏输入框并保持聚焦：中文输入法（IME）经它输入；点击页面任意处重新聚焦
  focusHiddenInput()
  window.addEventListener('click', focusHiddenInput)

  // 1. 判断模式并加载内容
  if (route.name === 'typing-chinese') {
    // 中文文章：整段照打（含中文标点），按 CPM 评定
    mode.value = 'chinese'
    // 错题本重练入口：?mistake=<id>，完成后无误即记一次通过
    const mistakeParam = route.query.mistake ? Number(route.query.mistake) : null
    if (mistakeParam && mistakeParam > 0) {
      mistakeMode = { mistakeId: mistakeParam }
    }
    const textId = Number(route.params.id)
    const res = await api.chineseText(textId)
    if (!res.ok) {
      alert('中文练习内容加载失败')
      router.push('/chinese')
      return
    }
    const text = res.data
    subject.value = text.category
    lines.value = buildLines(text.content, 'chinese')
    flatChars.value = lines.value.flat()
    advanceOverLocked()
    title.value = mistakeMode
      ? `错题重练：${text.title}`
      : `${text.title}${text.author ? ' · ' + text.author : ''}`
    subtitle.value = `${chineseCatName(text.category)} · 共 ${text.content.length} 字 · 逐字照打，中文标点也要输入`
    const startRes = await api.startSession('chinese', text.id, title.value, text.category)
    if (startRes.ok) sessionId.value = startRes.data
    startTimer()
    return
  } else if (route.name === 'typing-char') {
    // 常用字：看拼音 + 组词输入汉字，按 CPM 评定
    mode.value = 'char'
    // 错题本重练入口：?mistake=<id>
    const mistakeParam = route.query.mistake ? Number(route.query.mistake) : null
    if (mistakeParam && mistakeParam > 0) {
      mistakeMode = { mistakeId: mistakeParam }
    }
    const unit = route.query.unit ? Number(route.query.unit) : 0
    const isRandom = route.query.random === '1'
    let list = null
    if (mistakeMode) {
      // 错题重练：数据来自 MistakesView 传入
      try {
        const data = JSON.parse(sessionStorage.getItem('typing_char_mistake') || 'null')
        if (data && Number(data.mistakeId) === mistakeParam && data.char) {
          list = [data.char]
        }
      } catch { /* ignore */ }
      if (!list) {
        alert('错题数据已失效，请从错题本重新进入')
        router.push('/mistakes')
        return
      }
    } else if (isRandom) {
      const res = await api.randomCommonChars(unit, 0, 25)
      if (res.ok) list = res.data
    } else {
      const res = await api.commonChars({ unit, size: 25 })
      if (res.ok) list = res.data.list || []
    }
    if (!list || list.length === 0) {
      alert('常用字数据加载失败')
      router.push('/chinese')
      return
    }
    chars.value = list
    charStatus.value = list.map(() => '')
    charIdx.value = 0
    charInput.value = ''
    subject.value = 'char'
    const first = chars.value[0]
    if (mistakeMode) {
      title.value = `错题重练：${first.ch}`
      subtitle.value = `拼音：${first.pinyin} · 组词：${first.word}`
    } else if (isRandom) {
      title.value = `常用字 · 随机 ${list.length} 字`
      subtitle.value = `共 ${list.length} 字 · 看拼音与组词输入汉字 · 速度按 CPM（字/分）计算`
    } else {
      title.value = `常用字 · Unit ${unit}`
      subtitle.value = `共 ${list.length} 字 · 看拼音与组词输入汉字 · 速度按 CPM（字/分）计算`
    }
    const startRes = await api.startSession('chinese_char', first.id, title.value, 'char')
    if (startRes.ok) sessionId.value = startRes.data
    startTimer()
    return
  } else if (route.name === 'typing-symbol') {
    // 符号专项：数据来自 CodePracticeView
    mode.value = 'symbol'
    const lang = route.query.lang || 'java'
    subject.value = lang
    let data = null
    try {
      data = JSON.parse(sessionStorage.getItem('typing_symbols') || 'null')
    } catch { /* ignore */ }
    if (!data || !Array.isArray(data.symbols) || data.symbols.length === 0) {
      alert('符号练习数据已失效，请重新选择')
      router.push('/code')
      return
    }
    symbolList.value = data.symbols
    symbolStatus.value = data.symbols.map(() => '')
    const totalLen = data.symbols.reduce((s, x) => s + x.text.length, 0)
    title.value = `${lang === 'java' ? 'Java' : 'Python'} · 符号专项`
    subtitle.value = `${data.symbols.length} 组 · 共 ${totalLen} 个字符 · 练括号配对与组合符号`
    const startRes = await api.startSession('code', data.symbols[0].id, title.value, lang)
    if (startRes.ok) sessionId.value = startRes.data
    startTimer()
    return
  }
  if (route.name === 'typing-code') {
    const snippetId = Number(route.params.id)
    const lang = route.query.lang || 'java'
    const practiceMode = route.query.mode || 'full'   // full 整段 / cloze 补全
    subject.value = lang
    if (practiceMode === 'cloze') {
      // 代码补全：拉取挖空片段
      mode.value = 'code'
      isCloze.value = true
      const res = await api.snippetCloze(snippetId, 0.6)
      if (!res.ok) {
        alert('代码补全数据加载失败')
        router.push('/code')
        return
      }
      const built = buildLinesFromSegments(res.data.segments, lang)
      lines.value = built.lines
      flatChars.value = lines.value.flat()
      clozeBlankCount.value = built.blankCount
      advanceOverLocked()
      title.value = res.data.title + ' · 代码补全'
      subtitle.value = `${lang === 'java' ? 'Java' : 'Python'} · 照着骨架补全 ${built.blankCount} 个字符`
    } else {
      mode.value = 'code'
      isCloze.value = false
      const res = await api.request(`/api/content/snippets/${snippetId}`)
      if (!res.ok) {
        alert('代码片段加载失败')
        router.push('/code')
        return
      }
      title.value = res.data.title
      lines.value = buildLines(res.data.code, lang)
      flatChars.value = lines.value.flat()
      advanceOverLocked() // 首行若是注释等锁定内容，光标直接落到第一个可输入字符
      const typableCount = flatChars.value.filter(c => !c.locked).length
      subtitle.value = `${lang === 'java' ? 'Java' : 'Python'} · ${res.data.category} · 需输入 ${typableCount} 字符（注释灰显，不用敲）`
    }
    const startRes = await api.startSession('code', snippetId, title.value, lang)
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
  window.removeEventListener('click', focusHiddenInput)
  if (!finished.value && sessionId.value) {
    api.abandonSession(sessionId.value)
  }
})
</script>
