<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const saving = ref(false)
const message = ref('')
const form = reactive({
  realName: '',
  phone: '',
  address: ''
})

watch(
  () => userStore.currentUser,
  (user) => {
    form.realName = user?.realName || ''
    form.phone = user?.phone || ''
    form.address = user?.address || ''
  },
  { immediate: true }
)

async function ensureLogin() {
  if (!userStore.isLogin) {
    await userStore.loadCurrentUser()
  }
}

function goLogin() {
  router.push({
    path: '/login',
    query: { redirect: '/profile' }
  })
}

async function saveProfile() {
  saving.value = true
  message.value = ''
  try {
    await userStore.updateProfile({ ...form })
    message.value = '默认收货信息已保存'
  } catch (error) {
    message.value = error.message || '保存失败'
  } finally {
    saving.value = false
  }
}

onMounted(ensureLogin)
</script>

<template>
  <main class="front-page">
    <section class="topbar">
      <div>
        <p class="eyebrow">个人信息</p>
        <h1>默认收货信息</h1>
      </div>
      <div class="user-nav">
        <RouterLink class="admin-link" to="/coupons">我的优惠券</RouterLink>
        <RouterLink class="admin-link" to="/">返回首页</RouterLink>
      </div>
    </section>

    <section v-if="!userStore.isLogin" class="login-notice">
      <strong>请先登录</strong>
      <p>登录后可维护默认收货人、手机号和地址，确认订单页会自动带出。</p>
      <button class="primary-btn" type="button" @click="goLogin">去登录</button>
    </section>

    <section v-else class="detail-layout">
      <div class="order-panel">
        <p class="record-label">下单自动带出</p>
        <h2>收货信息维护</h2>
        <form class="receiver-form" @submit.prevent="saveProfile">
          <label>
            收货人
            <input v-model.trim="form.realName" type="text" placeholder="请输入收货人姓名" />
          </label>
          <label>
            手机号
            <input v-model.trim="form.phone" type="tel" placeholder="请输入手机号" />
          </label>
          <label>
            默认地址
            <textarea v-model.trim="form.address" placeholder="例如：幸福社区1号楼门口自提点"></textarea>
          </label>
          <p v-if="message" class="form-message">{{ message }}</p>
          <button class="primary-btn wide" type="submit" :disabled="saving">
            {{ saving ? '保存中...' : '保存默认收货信息' }}
          </button>
        </form>
      </div>

      <aside class="result-panel">
        <h2>使用说明</h2>
        <div class="checkout-note">
          <span>确认订单页</span>
          <p>这里保存的姓名、电话和地址会自动带到确认订单页，你也可以在下单前临时改动。</p>
        </div>
        <div class="checkout-note">
          <span>当前资料</span>
          <p>{{ form.realName || '未填写收货人' }}</p>
          <p>{{ form.phone || '未填写手机号' }}</p>
          <p>{{ form.address || '未填写地址' }}</p>
        </div>
      </aside>
    </section>
  </main>
</template>
