// 统一 API 封装（32 节登录功能）：自动携带 JWT、解包 ApiResponse 信封、401 踢回登录页。
// App.vue 所有请求都走这里，不再裸 fetch。
const TOKEN_KEY = 'oryxos.token'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function clearToken() {
  localStorage.removeItem(TOKEN_KEY)
}

// 401 时的回调（App.vue 注入：清认证状态回登录页）。默认空操作避免未注入时报错。
let onUnauthorized = () => {}
export function setUnauthorizedHandler(fn) {
  onUnauthorized = fn
}

/**
 * 发起 API 请求并解包统一信封。
 * @param {string} path 如 '/api/v1/agents'
 * @param {object} [options] fetch options；body 为对象时请自行 JSON.stringify（会自动补 Content-Type）
 * @returns {Promise<*>} body.data
 * @throws {Error} code !== 0 或网络失败；401 先清 token 并触发 onUnauthorized
 */
export async function api(path, options = {}) {
  const headers = { ...(options.headers || {}) }
  const token = getToken()
  if (token) headers.Authorization = `Bearer ${token}`
  if (options.body && !headers['Content-Type']) headers['Content-Type'] = 'application/json'

  const res = await fetch(path, { ...options, headers })

  if (res.status === 401) {
    clearToken()
    onUnauthorized()
    const body = await res.json().catch(() => null)
    throw new Error(body?.message || '未认证或登录已过期')
  }

  const body = await res.json()
  if (body.code !== 0) throw new Error(body.message || '请求失败')
  return body.data
}
