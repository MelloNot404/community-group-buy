<script setup>
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const receiving = ref(false)
const message = ref('')

const coupon = computed(() => userStore.coupons[0] || null)
const hasReceived = computed(() => Number(userStore.currentUser?.couponStatus || 0) > 0)

async function initPage() {
  if (!userStore.isLogin) {
    await userStore.loadCurrentUser()
  }
  if (userStore.isLogin) {
    loading.value = true
    try {
      await userStore.loadCoupons()
    } catch (error) {
      message.value = error.message || '获取优惠券失败'
    } finally {
      loading.value = false
    }
  }
}

function goLogin() {
  router.push({
    path: '/login',
    query: { redirect: '/coupons' }
  })
}

async function receiveCoupon() {
  receiving.value = true
  message.value = ''
  try {
    await userStore.receiveCoupon()
    message.value = '优惠券领取成功，下单满100元即可使用'
  } catch (error) {
    message.value = error.message || '领取失败'
  } finally {
    receiving.value = false
  }
}

onMounted(initPage)
</script>

<template>
  <main class="front-page">
    <section class="topbar">
      <div>
        <p class="eyebrow">优惠券中心</p>
        <h1>满100减20</h1>
      </div>
      <div class="user-nav">
        <RouterLink class="admin-link" to="/profile">个人信息</RouterLink>
        <RouterLink class="admin-link" to="/">返回首页</RouterLink>
      </div>
    </section>

    <section v-if="!userStore.isLogin" class="login-notice">
      <strong>请先登录</strong>
      <p>登录后可领取固定优惠券，每个用户只能领取一次，确认订单页满100元可以抵扣20元。</p>
      <button class="primary-btn" type="button" @click="goLogin">去登录</button>
    </section>

    <section v-else class="confirm-layout">
      <div class="order-panel">
        <p class="record-label">最小闭环版</p>
        <h2>我的优惠券</h2>
        <p v-if="message" class="form-message">{{ message }}</p>
        <section class="coupon-card">
          <div class="coupon-card-main">
            <p class="coupon-badge">固定券</p>
            <h3>满100减20</h3>
            <p>订单金额满100元时可在确认订单页选择使用。</p>
          </div>
          <div class="coupon-card-side">
            <strong>¥20</strong>
            <span>满100可用</span>
          </div>
        </section>

        <section v-if="loading" class="empty-state">正在加载优惠券...</section>

        <section v-else class="checkout-note">
          <span>当前状态</span>
          <p v-if="coupon">{{ coupon.statusText }}</p>
          <p v-else-if="hasReceived">已领取</p>
          <p v-else>未领取</p>
          <p v-if="coupon?.receivedAt">领取时间：{{ coupon.receivedAt }}</p>
          <p v-if="coupon?.usedAt">使用时间：{{ coupon.usedAt }}</p>
        </section>

        <button
          v-if="!hasReceived"
          class="primary-btn wide"
          type="button"
          :disabled="receiving"
          @click="receiveCoupon"
        >
          {{ receiving ? '领取中...' : '立即领取优惠券' }}
        </button>
      </div>

      <aside class="result-panel">
        <h2>使用说明</h2>
        <div class="checkout-note">
          <span>领取规则</span>
          <p>每个前台用户只可领取一次，领取后会在这里显示“未使用”或“已使用”。</p>
        </div>
        <div class="checkout-note">
          <span>下单规则</span>
          <p>确认订单页只有订单金额达到100元时，才会允许选择这张优惠券。下单成功后状态会变成已使用。</p>
        </div>
      </aside>
    </section>
  </main>
</template>
