<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const submitting = ref(false)
const message = ref('')
const captchaUrl = ref('')
const form = reactive({
  username: '',
  password: '',
  realName: '',
  phone: '',
  captcha: ''
})

const isRegister = computed(() => route.name === 'register')
const title = computed(() => (isRegister.value ? '用户注册' : '用户登录'))

function refreshCaptcha() {
  captchaUrl.value = `/api/front/user/captcha?t=${Date.now()}`
  form.captcha = ''
}

watch(isRegister, () => {
  message.value = ''
  if (isRegister.value) {
    refreshCaptcha()
  }
})

onMounted(() => {
  if (isRegister.value) {
    refreshCaptcha()
  }
})

async function submitAuth() {
  message.value = ''
  if (!form.username || !form.password) {
    message.value = '请填写账号和密码'
    return
  }
  if (isRegister.value && (!form.realName || !form.phone)) {
    message.value = '请填写姓名和手机号'
    return
  }
  if (isRegister.value && !form.captcha) {
    message.value = '请填写图形验证码'
    return
  }

  submitting.value = true
  try {
    if (isRegister.value) {
      await userStore.register({ ...form })
      message.value = '注册成功，请登录'
      router.push('/login')
      return
    }
    await userStore.login({
      username: form.username,
      password: form.password
    })
    router.push(route.query.redirect || '/')
  } catch (error) {
    message.value = error.message || '操作失败'
    if (isRegister.value) {
      refreshCaptcha()
    }
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <main class="front-page auth-page">
    <RouterLink class="back-link" to="/">返回团购首页</RouterLink>

    <section class="auth-panel">
      <p class="eyebrow">社区团购</p>
      <h1>{{ title }}</h1>

      <form class="receiver-form" @submit.prevent="submitAuth">
        <label>
          登录账号
          <input v-model.trim="form.username" type="text" autocomplete="username" placeholder="请输入账号" />
        </label>
        <label>
          登录密码
          <input v-model.trim="form.password" type="password" autocomplete="current-password" placeholder="请输入密码" />
        </label>
        <label v-if="isRegister">
          姓名
          <input v-model.trim="form.realName" type="text" autocomplete="name" placeholder="请输入姓名" />
        </label>
        <label v-if="isRegister">
          手机号
          <input v-model.trim="form.phone" type="tel" autocomplete="tel" placeholder="请输入手机号" />
        </label>
        <label v-if="isRegister">
          图形验证码
          <div class="captcha-row">
            <input v-model.trim="form.captcha" type="text" maxlength="4" placeholder="请输入验证码" />
            <button type="button" class="captcha-button" @click="refreshCaptcha">
              <img v-if="captchaUrl" :src="captchaUrl" alt="验证码" />
            </button>
          </div>
        </label>

        <p v-if="message" class="form-message">{{ message }}</p>
        <button class="primary-btn wide" type="submit" :disabled="submitting">
          {{ submitting ? '提交中...' : title }}
        </button>
      </form>

      <div class="auth-switch">
        <RouterLink v-if="isRegister" to="/login">已有账号，去登录</RouterLink>
        <RouterLink v-else to="/register">没有账号，去注册</RouterLink>
      </div>
    </section>
  </main>
</template>
