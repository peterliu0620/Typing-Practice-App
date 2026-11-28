/* ============ API 封装：统一请求、token 管理 ============ */
const TOKEN_KEY = 'typing_token'
const USER_KEY = 'typing_user'

function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

function setAuth(token, user) {
  localStorage.setItem(TOKEN_KEY, token)
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

function clearAuth() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

function getUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch {
    return null
  }
}

/**
 * 统一请求。返回 { ok, code, message, data }
 * 401 时清理登录态并跳转登录页
 */
export async function request(url, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) }
  const token = getToken()
  if (token) headers['Authorization'] = `Bearer ${token}`

  let res
  try {
    res = await fetch(url, { ...options, headers })
  } catch (e) {
    return { ok: false, code: -1, message: '网络连接失败，请检查服务是否启动' }
  }

  if (res.status === 401) {
    clearAuth()
    location.hash = '#/login'
    return { ok: false, code: 401, message: '未登录或登录已过期' }
  }

  let body = null
  try {
    body = await res.json()
  } catch {
    return { ok: false, code: res.status, message: '服务响应异常' }
  }
  return { ok: body.code === 200, ...body }
}

export const api = {
  // ---- 通用请求（TypingView 等需要直接拼 URL 的场景） ----
  request,

  // ---- 用户 ----
  register: (username, password, nickname) =>
    request('/api/user/register', {
      method: 'POST',
      body: JSON.stringify({ username, password, nickname })
    }),

  login: (username, password) =>
    request('/api/user/login', {
      method: 'POST',
      body: JSON.stringify({ username, password })
    }),

  me: () => request('/api/user/me'),

  // ---- 内容：代码 ----
  snippetMeta: () => request('/api/content/snippets/meta'),
  snippets: (params) => {
    const q = new URLSearchParams()
    Object.entries(params).forEach(([k, v]) => {
      if (v !== '' && v != null && !(typeof v === 'number' && v === 0 && k === 'difficulty')) {
        q.set(k, v)
      }
    })
    return request(`/api/content/snippets?${q.toString()}`)
  },
  randomSnippet: (lang) => request(`/api/content/snippets/random?lang=${lang}`),

  // 代码补全：把片段解析为「可见骨架 + 待输入空位」
  snippetCloze: (id, ratio = 0.6) => request(`/api/content/snippets/${id}/cloze?ratio=${ratio}`),

  // ---- 内容：符号 / 代码模式专项 ----
  symbolMeta: () => request('/api/content/symbols/meta'),
  symbols: (params) => {
    const q = new URLSearchParams()
    Object.entries(params).forEach(([k, v]) => {
      if (v !== '' && v != null && !(typeof v === 'number' && v === 0 && k === 'difficulty')) {
        q.set(k, v)
      }
    })
    return request(`/api/content/symbols?${q.toString()}`)
  },
  randomSymbols: (lang, category, difficulty, count) => {
    const q = new URLSearchParams({ lang, count })
    if (category) q.set('category', category)
    if (difficulty) q.set('difficulty', difficulty)
    return request(`/api/content/symbols/random?${q.toString()}`)
  },

  // ---- 内容：词汇 ----
  wordMeta: () => request('/api/content/words/meta'),
  words: (params) => {
    const q = new URLSearchParams()
    Object.entries(params).forEach(([k, v]) => {
      if (v !== '' && v != null && !(typeof v === 'number' && v === 0 && k === 'unit')) {
        q.set(k, v)
      }
    })
    return request(`/api/content/words?${q.toString()}`)
  },
  randomWords: (book, count) => request(`/api/content/words/random?book=${book}&count=${count}`),

  // ---- 内容：中文文本 ----
  chineseMeta: () => request('/api/content/chinese/meta'),
  chineseTexts: (params) => {
    const q = new URLSearchParams()
    Object.entries(params).forEach(([k, v]) => {
      if (v !== '' && v != null && !(typeof v === 'number' && v === 0 && k === 'difficulty')) {
        q.set(k, v)
      }
    })
    return request(`/api/content/chinese?${q.toString()}`)
  },
  chineseText: (id) => request(`/api/content/chinese/${id}`),
  randomChineseText: (category) => request(`/api/content/chinese/random?category=${category}`),

  // ---- 内容：常用汉字 ----
  charMeta: () => request('/api/content/chars/meta'),
  commonChars: (params) => {
    const q = new URLSearchParams()
    Object.entries(params).forEach(([k, v]) => {
      if (v !== '' && v != null && !(typeof v === 'number' && v === 0 && (k === 'unit' || k === 'difficulty'))) {
        q.set(k, v)
      }
    })
    return request(`/api/content/chars?${q.toString()}`)
  },
  randomCommonChars: (unit, difficulty, count) => {
    const q = new URLSearchParams({ count })
    if (unit) q.set('unit', unit)
    if (difficulty) q.set('difficulty', difficulty)
    return request(`/api/content/chars/random?${q.toString()}`)
  },

  // ---- 练习 ----
  startSession: (type, refId, title, subject) =>
    request('/api/practice/sessions', {
      method: 'POST',
      body: JSON.stringify({ type, refId, title, subject })
    }),

  finishSession: (sessionId, payload) =>
    request(`/api/practice/sessions/${sessionId}/finish`, {
      method: 'POST',
      body: JSON.stringify(payload)
    }),

  abandonSession: (sessionId) =>
    request(`/api/practice/sessions/${sessionId}/abandon`, { method: 'POST' }),

  records: (type, page = 0, size = 20) =>
    request(`/api/practice/records?page=${page}&size=${size}${type ? `&type=${type}` : ''}`),

  recordsChart: (type) => request(`/api/practice/records/chart?type=${type}`),

  mistakes: (type, page = 0, size = 50) =>
    request(`/api/practice/mistakes?page=${page}&size=${size}${type ? `&type=${type}` : ''}`),

  mistakePracticed: (id) =>
    request(`/api/practice/mistakes/${id}/practiced`, { method: 'POST' }),

  deleteMistake: (id) => request(`/api/practice/mistakes/${id}`, { method: 'DELETE' }),

  stats: () => request('/api/practice/stats'),

  // ---- 排行 ----
  leaderboard: (type, period) =>
    request(`/api/rank/leaderboard?period=${period}${type ? `&type=${type}` : ''}`),

  checkin: () => request('/api/rank/checkin', { method: 'POST' }),

  myCheckin: () => request('/api/rank/checkin/my'),

  achievements: () => request('/api/rank/achievements/my'),

  // ---- 工具 ----
  setAuth,
  clearAuth,
  getUser,
  getToken
}
