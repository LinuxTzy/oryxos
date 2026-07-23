<script setup>
import { ref } from 'vue'
import { api, setToken } from '../api.js'
import logoUrl from '../assets/logo.svg'

const emit = defineEmits(['login-success'])

// 默认预填开发账户（32 节要求：默认账号 admin、密码 1，方便开发调试；生产经 ORYXOS_ADMIN_PASSWORD 改后此处仅作占位默认值）
const username = ref('admin')
const password = ref('1')
const busy = ref(false)
const error = ref(null)

async function submit() {
  if (busy.value) return
  busy.value = true
  error.value = null
  try {
    const data = await api('/api/v1/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username: username.value.trim(), password: password.value }),
    })
    setToken(data.token)
    emit('login-success', { username: data.username })
  } catch (e) {
    // 账密错误（40101）话术来自后端；网络层失败给可读提示
    error.value = e.message === 'Failed to fetch' ? '服务不可达，请稍后重试' : e.message
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <form class="login-card" @submit.prevent="submit">
      <img :src="logoUrl" alt="OryxOS" class="login-logo" />
      <p class="login-sub">装在你自己基础设施上的分布式 AI Agent 操作系统</p>

      <label class="login-label" for="login-username">用户名</label>
      <input id="login-username" v-model="username" class="gen-input" autocomplete="username" />

      <label class="login-label" for="login-password">密码</label>
      <input
        id="login-password"
        v-model="password"
        class="gen-input"
        type="password"
        autocomplete="current-password"
      />

      <p v-if="error" class="error">{{ error }}</p>

      <button class="login-btn" type="submit" :disabled="busy || !username.trim()">
        {{ busy ? '登录中…' : '登 录' }}
      </button>

      <!-- SSO 预留入口：后期替换为 /api/v1/auth/sso/authorize 跳转 -->
      <button class="login-sso" type="button" disabled>SSO 登录（即将支持）</button>
    </form>
  </div>
</template>

<style scoped>
/* 与主界面同源的设计 token（tokens.css 全局加载）：黑底、品牌橙、--bg-soft 卡片、5px 圆角 */
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}
.login-card {
  width: 100%;
  max-width: 360px;
  background: var(--bg-soft);
  border: 1px solid var(--border);
  border-radius: var(--radius);
  padding: 32px 28px 24px;
  display: flex;
  flex-direction: column;
}
.login-logo {
  width: 128px;
  height: auto;
  margin: 0 auto 10px;
  display: block;
}
.login-sub {
  text-align: center;
  color: var(--text-3);
  font-size: 12px;
  line-height: 1.6;
  margin: 0 0 24px;
}
.login-label {
  font-size: 12px;
  color: var(--text-2);
  margin-bottom: 6px;
}
/* 输入框直接复用主界面 .gen-input 的视觉变量（.gen-input 是 App.vue scoped，这里按同值重写） */
.gen-input {
  background: var(--bg-mute);
  color: var(--text-1);
  border: 1px solid var(--border);
  border-radius: 6px;
  padding: 8px 10px;
  font-size: 13px;
  margin-bottom: 14px;
  width: 100%;
}
.gen-input:focus {
  outline: none;
  border-color: var(--brand);
}
.error {
  color: var(--err);
  font-size: 13px;
  margin: 0 0 12px;
}
/* 登录主按钮：品牌橙实心（主界面唯一的幽灵按钮之外的变体），hover 用 --brand-2 */
.login-btn {
  background: var(--brand);
  color: #000;
  border: none;
  border-radius: 6px;
  padding: 9px 0;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
}
.login-btn:hover:not(:disabled) {
  background: var(--brand-2);
}
.login-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
/* SSO 占位：置灰禁用态，视觉预留 */
.login-sso {
  margin-top: 10px;
  background: none;
  border: none;
  color: var(--text-3);
  font-size: 12px;
  cursor: not-allowed;
  padding: 6px 0;
}
</style>
