<template>
  <div>
    <h1 class="page-title">📕 错题本</h1>
    <p class="page-desc">练习中出错的单词和代码片段会自动收录到这里。重练通过 2 次即标记掌握。</p>

    <div class="tabs">
      <div class="tab" :class="{ active: type === '' }" @click="switchType('')">全部</div>
      <div class="tab" :class="{ active: type === 'word' }" @click="switchType('word')">📖 单词</div>
      <div class="tab" :class="{ active: type === 'code' }" @click="switchType('code')">☕🐍 代码</div>
    </div>

    <div v-if="loading" class="loading">加载中…</div>
    <div v-else-if="list.length === 0" class="empty">🎉 太棒了，暂无待攻克的错题</div>
    <div v-else>
      <div v-for="m in list" :key="m.id" class="list-item" style="cursor:default">
        <div>
          <div class="li-title">
            {{ m.title }}
            <span class="tag" style="margin-left:8px">{{ m.type === 'word' ? '单词' : '代码' }}</span>
          </div>
          <div class="li-desc" v-if="m.translation">{{ m.translation }}</div>
          <div class="li-desc">累计错误 {{ m.errorCount }} 次 · 已重练通过 {{ m.masteredCount }}/2</div>
        </div>
        <div class="li-meta">
          <button
            v-if="m.type === 'word'"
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
