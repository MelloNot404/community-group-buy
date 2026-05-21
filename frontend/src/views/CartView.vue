<script setup>
import { computed, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { useOrderStore } from '@/stores/order'

const router = useRouter()
const cartStore = useCartStore()
const orderStore = useOrderStore()
const message = ref('')
const checking = ref(false)

const hasItems = computed(() => cartStore.items.length > 0)
const canCheckout = computed(() => cartStore.itemCount > 0 && !cartStore.hasUnavailableItems && !checking.value)
const unavailableCount = computed(() => {
  return cartStore.items.filter((item) => Number(item.stock || 0) <= 0 || Number(item.stock || 0) < Number(item.quantity || 0)).length
})

function money(value) {
  return Number(value || 0).toFixed(2)
}

function stockLabel(item) {
  const stock = Number(item.stock || 0)
  const quantity = Number(item.quantity || 0)
  if (stock <= 0) {
    return '暂时售罄'
  }
  if (stock < quantity) {
    return `库存不足 · 当前仅剩 ${stock}`
  }
  if (stock <= 5) {
    return `库存紧张 · 剩余 ${stock}`
  }
  return `库存 ${stock}`
}

function showMessage(text) {
  message.value = text || ''
  if (message.value) {
    window.setTimeout(() => {
      message.value = ''
    }, 1800)
  }
}

function changeQuantity(item, delta) {
  const result = cartStore.updateQuantity(item.id, Number(item.quantity || 1) + delta)
  showMessage(result.message)
}

async function checkout() {
  if (!hasItems.value) {
    return
  }
  checking.value = true
  try {
    const result = await cartStore.refreshStock()
    if (result.unavailable.length > 0) {
      showMessage('库存已变化，请确认购物车数量后再结算')
      return
    }
    orderStore.setOrderItems(cartStore.items.filter((item) => Number(item.quantity || 0) > 0))
    router.push({
      path: '/confirm-order',
      query: { source: 'cart' }
    })
  } catch (error) {
    showMessage(error.message || '库存校验失败，请稍后重试')
  } finally {
    checking.value = false
  }
}
</script>

<template>
  <main class="front-page">
    <section class="topbar">
      <div>
        <p class="eyebrow">购物车</p>
        <h1>待提交的团购商品</h1>
      </div>
      <RouterLink class="admin-link" to="/">继续选购</RouterLink>
    </section>

    <p v-if="message" class="form-message">{{ message }}</p>

    <section v-if="!hasItems" class="empty-state">
      购物车还是空的，去首页选择团购商品吧
    </section>

    <section v-else class="cart-layout">
      <div class="cart-list">
        <section class="cart-banner">
          <div>
            <p class="record-label">结算提醒</p>
            <h2>提交前会再次校验库存，避免下单时数量失真</h2>
          </div>
          <div class="cart-banner-stats">
            <div class="market-stat green">
              <span>商品件数</span>
              <strong>{{ cartStore.itemCount }}</strong>
            </div>
            <div class="market-stat warm">
              <span>异常商品</span>
              <strong>{{ unavailableCount }}</strong>
            </div>
          </div>
        </section>

        <article v-for="item in cartStore.items" :key="item.id" class="cart-item">
          <div class="mini-cover">
            <img v-if="item.imgUrl" :src="item.imgUrl" :alt="item.name" />
            <span v-else>{{ item.name.slice(0, 2) }}</span>
          </div>

          <div class="cart-item-main">
            <h2>{{ item.name }}</h2>
            <p>{{ item.description }}</p>
            <div class="price-row compact">
              <strong>￥{{ money(item.groupPrice) }}</strong>
              <del>￥{{ money(item.price) }}</del>
              <span :class="{ danger: Number(item.stock || 0) <= 0 || Number(item.stock || 0) < Number(item.quantity || 0) }">
                {{ stockLabel(item) }}
              </span>
            </div>
          </div>

          <div class="cart-actions">
            <div class="quantity-row">
              <button type="button" :disabled="Number(item.quantity || 0) <= 1" @click="changeQuantity(item, -1)">-</button>
              <strong>{{ item.quantity }}</strong>
              <button type="button" :disabled="Number(item.quantity || 0) >= Number(item.stock || 0)" @click="changeQuantity(item, 1)">+</button>
            </div>
            <button class="ghost-btn small" type="button" @click="cartStore.removeItem(item.id)">移除</button>
          </div>

          <strong class="cart-subtotal">￥{{ money(item.groupPrice * item.quantity) }}</strong>
        </article>
      </div>

      <aside class="result-panel">
        <h2>结算信息</h2>
        <p>共 {{ cartStore.itemCount }} 件商品</p>
        <p v-if="cartStore.hasUnavailableItems" class="form-message">有商品库存不足，请调整后结算</p>
        <div class="summary-row">
          <span>合计</span>
          <strong>￥{{ money(cartStore.totalPrice) }}</strong>
        </div>
        <div class="checkout-note">
          <span>自提说明</span>
          <p>下单成功后可在“我的订单”查看记录，等待社区通知后到自提点领取。</p>
        </div>
        <button class="primary-btn wide" type="button" :disabled="!canCheckout" @click="checkout">
          {{ checking ? '校验库存中...' : '去确认订单' }}
        </button>
        <button type="button" @click="cartStore.clearCart()">清空购物车</button>
      </aside>
    </section>
  </main>
</template>
