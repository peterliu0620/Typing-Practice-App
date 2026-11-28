<template>
  <div>
    <h1 class="page-title">📕 错题本</h1>
    <p class="page-desc">练习中出错的单词、代码片段和中文文章会自动收录到这里。重练通过 2 次即标记掌握。</p>

    <div class="tabs">
      <div class="tab" :class="{ active: type === '' }" @click="switchType('')">全部</div>
      <div class="tab" :class="{ active: type === 'word' }" @click="switchType('word')">📖 单词</div>
      <div class="tab" :class="{ active: type === 'code' }" @click="switchType('code')">☕🐍 代码</div>
      <div class="tab" :class="{ active: type === 'chinese' }" @click="switchType('chinese')">📜 中文</div>
      <div class="tab" :class="{ active: type === 'chinese_char' }" @click="switchType('chinese_char')">🔤 常用字</div>
    </div>

    <div v-if="loading" class="loading">加载中…</div>
    <div v-else-if="list.length === 0" class="empty">🎉 太棒了，暂无待攻克的错题</div>
    <div v-else>
      <div v-for="m in list" :key="m.id" class="list-item" style="cursor:default">
        <div>
          <div class="li-title">
            {{ m.title }}
            <span class="tag" style="margin-left:8px">{{ m.type === 'word' ? '单词' : (m.type === 'chinese' ? '中文' : (m.type === 'chinese_char' ? '常用字' : '代码')) }}</span>
          </div>
          <div class="li-desc" v-if="m.translation">{{ m.translation }}</div>
          <div class="li-desc">累计错误 {{ m.errorCount }} 次 · 已重练通过 {{ m.masteredCount }}/2</div>
        </div>
        <div class="li-meta">
          <button
            v-if="m.type === 'word' || m.type === 'chinese' || m.type === 'chinese_char'"
            class="btn-primary btn-sm"
            @click="practice(m)"
          >重练</button>
          <button class="btn-ghost btn-sm" @click="remove(m)">删除</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../api'

const router = useRouter()
const type = ref('')
const loading = ref(true)
const list = ref([])

async function load() {
  loading.value = true
  const res = await api.mistakes(type.value, 0, 50)
  if (res.ok) list.value = res.data.list || []
  loading.value = false
}

function switchType(t) {
  type.value = t
  load()
}

function practice(m) {
  if (m.type === 'chinese') {
    // 中文错题重练：直接回到出错的文章，mistake id 通过 query 传递，完成后无误即记一次通过
    router.push(`/typing/chinese/${m.refId}?mistake=${m.id}`)
    return
  }
  if (m.type === 'chinese_char') {
    // 常用字错题重练：数据存入 sessionStorage 供打字页读取，拼音/组词从 translation 还原
    const [pinyin, word] = String(m.translation || ' · ').split(' · ')
    sessionStorage.setItem('typing_char_mistake', JSON.stringify({
      mistakeId: m.id,
      char: { id: m.refId, ch: m.title, pinyin: pinyin || '', word: word || '' }
    }))
    router.push(`/typing/char?mistake=${m.id}`)
    return
  }
  // 单词错题重练：把数据存入 sessionStorage 供打字页读取
  sessionStorage.setItem('typing_mistake', JSON.stringify({
    mistakeId: m.id,
    book: subjectGuess(m),
    id: m.refId,
    word: m.title,
    translation: m.translation,
    phonetic: ''
  }))
  router.push(`/typing/mistake/${m.id}`)
}

function subjectGuess(m) {
  // 错题未存词书信息，默认按六级处理（考研词同样兼容：打字流程不依赖词书）
  return 'cet6'
}

async function remove(m) {
  if (!confirm(`确定删除错题「${m.title}」？`)) return
  const res = await api.deleteMistake(m.id)
  if (res.ok) {
    list.value = list.value.filter(x => x.id !== m.id)
  }
}

onMounted(load)
</script>
