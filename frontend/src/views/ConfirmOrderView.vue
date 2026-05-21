<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { useOrderStore } from '@/stores/order'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const orderStore = useOrderStore()
const userStore = useUserStore()
const message = ref('')
const submitting = ref(false)
const receiver = reactive({
  receiverName: '',
  receiverPhone: '',
  address: ''
})
const selectedCoupon = ref(false)

const items = computed(() => orderStore.selectedItems)
const totalPrice = computed(() => orderStore.totalPrice)
const totalQuantity = computed(() => {
  return items.value.reduce((sum, item) => sum + Number(item.quantity || 0), 0)
})
const availableCoupon = computed(() => {
  return userStore.coupons.find((item) => Number(item.status) === 1) || null
})
const couponDiscount = computed(() => {
  return selectedCoupon.value && totalPrice.value >= 100 && availableCoupon.value
    ? Number(availableCoupon.value.discountAmount || 20)
    : 0
})
const payAmount = computed(() => {
  return Math.max(Number(totalPrice.value || 0) - couponDiscount.value, 0)
})

function money(value) {
  return Number(value || 0).toFixed(2)
}

function fillReceiverFromProfile() {
  receiver.receiverName = userStore.currentUser?.realName || ''
  receiver.receiverPhone = userStore.currentUser?.phone || ''
  receiver.address = userStore.currentUser?.address || ''
}

async function initPage() {
  if (!userStore.isLogin) {
    await userStore.loadCurrentUser()
  }
  if (userStore.isLogin) {
    fillReceiverFromProfile()
    try {
      await userStore.loadCoupons()
    } catch (error) {
      message.value = error.message || '获取优惠券失败'
    }
  }
}

function goLogin() {
  router.push({
    path: '/login',
    query: { redirect: route.fullPath }
  })
}

async function submitOrder() {
  if (items.value.length === 0) {
    router.push('/')
    return
  }
  if (!userStore.isLogin) {
    message.value = '请先登录后再提交订单'
    return
  }
  if (!receiver.receiverName || !receiver.receiverPhone || !receiver.address) {
    message.value = '请填写完整的收货信息'
    return
  }

  submitting.value = true
  message.value = ''
  try {
    if (route.query.source === 'cart') {
      const stockResult = await cartStore.refreshStock()
      if (stockResult.unavailable.length > 0) {
        orderStore.setOrderItems(cartStore.items.filter((item) => Number(item.quantity || 0) > 0))
        message.value = '库存已变化，请返回购物车确认数量后再提交'
        return
      }
      orderStore.setOrderItems(cartStore.items.filter((item) => Number(item.quantity || 0) > 0))
    }

    const purchasedItems = items.value.map((item) => ({ ...item }))
    await orderStore.submitOrder({
      ...receiver,
      couponSelected: selectedCoupon.value
    })
    if (route.query.source === 'cart') {
      cartStore.clearPurchased(purchasedItems)
    }
    await userStore.loadCurrentUser()
    await userStore.loadCoupons()
    message.value = '订单提交成功，请等待社区自提通知'
  } catch (error) {
    message.value = error.message || '提交订单失败'
  } finally {
    submitting.value = false
  }
}

onMounted(initPage)
</script>

<template>
  <main class="front-page">
    <RouterLink class="back-link" to="/">返回团购列表</RouterLink>

    <section v-if="items.length === 0 && !orderStore.orderResult" class="empty-state">
      还没有选择团购商品
    </section>

    <section v-else class="confirm-layout">
      <div class="order-panel">
        <p class="eyebrow">提交前确认</p>
        <h1>确认订单</h1>
        <section class="confirm-status-strip">
          <div class="detail-chip">
            <span>商品件数</span>
            <strong>{{ totalQuantity }} 件</strong>
          </div>
          <div class="detail-chip">
            <span>订单金额</span>
            <strong>¥{{ money(totalPrice) }}</strong>
          </div>
        </section>

        <section v-if="items.length" class="order-items">
          <article v-for="item in items" :key="item.id" class="order-item">
            <div class="mini-cover">
              <img v-if="item.imgUrl" :src="item.imgUrl" :alt="item.name" />
              <span v-else>{{ item.name.slice(0, 2) }}</span>
            </div>
            <div>
              <h2>{{ item.name }}</h2>
              <p>{{ item.description }}</p>
              <strong>¥{{ money(item.groupPrice) }} x {{ item.quantity }}</strong>
            </div>
          </article>
        </section>

        <section v-if="!userStore.isLogin" class="login-notice">
          <strong>请先登录</strong>
          <p>登录后提交的订单会绑定到你的账号，后续可以在“我的订单”里查看，也能自动带出默认收货信息。</p>
          <button class="primary-btn" type="button" @click="goLogin">去登录</button>
        </section>

        <form class="receiver-form" @submit.prevent="submitOrder">
          <p class="record-label">收货与自提信息</p>
          <label>
            收货人
            <input v-model.trim="receiver.receiverName" type="text" placeholder="请输入姓名" />
          </label>
          <label>
            手机号
            <input v-model.trim="receiver.receiverPhone" type="tel" placeholder="请输入手机号" />
          </label>
          <label>
            自提地址
            <textarea v-model.trim="receiver.address" placeholder="例如：幸福社区1号楼门口自提点"></textarea>
          </label>

          <section class="checkout-note">
            <span>优惠券</span>
            <label v-if="availableCoupon" class="coupon-option">
              <input v-model="selectedCoupon" type="checkbox" :disabled="totalPrice < 100" />
              <span>使用“{{ availableCoupon.name }}”</span>
            </label>
            <p v-if="availableCoupon && totalPrice < 100">当前订单未满100元，暂不可使用。</p>
            <p v-else-if="availableCoupon">本单可优惠 ¥{{ money(couponDiscount) }}</p>
            <p v-else>暂无可用优惠券，可到“优惠券”页面领取。</p>
          </section>

          <div class="summary-stack">
            <div class="summary-row">
              <span>商品金额</span>
              <strong>¥{{ money(totalPrice) }}</strong>
            </div>
            <div class="summary-row">
              <span>优惠金额</span>
              <strong>¥{{ money(couponDiscount) }}</strong>
            </div>
            <div class="summary-row final">
              <span>实付金额</span>
              <strong>¥{{ money(payAmount) }}</strong>
            </div>
          </div>

          <button class="primary-btn wide" type="submit" :disabled="submitting">
            {{ submitting ? '提交中...' : '提交订单' }}
          </button>
        </form>
      </div>

      <aside v-if="orderStore.orderResult" class="result-panel">
        <h2>提交成功</h2>
        <p>订单号：{{ orderStore.orderResult.orderNo }}</p>
        <p>提交时间：{{ orderStore.orderResult.createTime }}</p>
        <p>收货人：{{ orderStore.orderResult.receiver.receiverName }}</p>
        <p>订单金额：¥{{ money(orderStore.orderResult.totalPrice) }}</p>
        <p>优惠金额：¥{{ money(orderStore.orderResult.couponDiscount) }}</p>
        <p>实付金额：¥{{ money(orderStore.orderResult.payAmount) }}</p>
        <RouterLink class="primary-btn wide" to="/my-orders">查看我的订单</RouterLink>
        <button type="button" @click="orderStore.clearOrder(); router.push('/')">继续购买</button>
      </aside>

      <aside v-else class="result-panel">
        <h2>下单提示</h2>
        <p>确认订单页会自动带出你在“个人信息”里保存的默认收货信息，提交前仍可手动修改。</p>
        <div class="checkout-note">
          <span>优惠券规则</span>
          <p>固定优惠券为满100减20，只有已领取且未使用时才可勾选，后端下单时会再次校验。</p>
        </div>
        <p v-if="message" class="form-message">{{ message }}</p>
      </aside>
    </section>
  </main>
</template>
