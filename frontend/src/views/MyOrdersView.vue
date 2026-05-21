<script setup>
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import request from '@/api/request'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const errorMessage = ref('')
const feedback = ref('')
const orders = ref([])
const statusFilter = ref('all')
const cancelingId = ref(null)

const statusMap = {
  0: '待支付',
  1: '已支付',
  2: '已完成',
  3: '已取消'
}

const statusOptions = [
  { value: 'all', label: '全部' },
  { value: 1, label: '已支付' },
  { value: 2, label: '已完成' },
  { value: 3, label: '已取消' }
]

const filteredOrders = computed(() => {
  if (statusFilter.value === 'all') {
    return orders.value
  }
  return orders.value.filter((order) => Number(order.status) === Number(statusFilter.value))
})

function money(value) {
  return Number(value || 0).toFixed(2)
}

function statusText(status) {
  return statusMap[status] || '未知'
}

function statusClass(status) {
  return `status-${Number(status)}`
}

async function loadOrders() {
  if (!userStore.isLogin) {
    orders.value = []
    return
  }
  loading.value = true
  errorMessage.value = ''
  try {
    const res = await request.get('/front/orders/list')
    if (res.data.code !== 200) {
      throw new Error(res.data.msg || '获取订单失败')
    }
    orders.value = res.data.data.orders || []
  } catch (error) {
    errorMessage.value = error.message || '获取订单失败'
  } finally {
    loading.value = false
  }
}

async function cancelOrder(order) {
  if (!window.confirm(`确定取消订单 ${order.orderNo} 吗？取消后会恢复商品库存。`)) {
    return
  }
  cancelingId.value = order.id
  feedback.value = ''
  errorMessage.value = ''
  try {
    const res = await request.post(`/front/orders/cancel/${order.id}`)
    if (res.data.code !== 200) {
      throw new Error(res.data.msg || '取消订单失败')
    }
    await loadOrders()
    feedback.value = res.data.msg || '取消订单成功'
  } catch (error) {
    errorMessage.value = error.message || '取消订单失败'
  } finally {
    cancelingId.value = null
  }
}

function goLogin() {
  router.push({
    path: '/login',
    query: { redirect: '/my-orders' }
  })
}

onMounted(async () => {
  if (!userStore.isLogin) {
    await userStore.loadCurrentUser()
  }
  await loadOrders()
})
</script>

<template>
  <main class="front-page">
    <section class="topbar">
      <div>
        <p class="eyebrow">我的订单</p>
        <h1>团购订单记录</h1>
      </div>
      <div class="user-nav">
        <RouterLink class="admin-link" to="/profile">个人信息</RouterLink>
        <RouterLink class="admin-link" to="/">继续逛团购</RouterLink>
      </div>
    </section>

    <section v-if="!userStore.isLogin" class="empty-state">
      <p>登录后可以查看你的真实订单记录。</p>
      <button class="primary-btn" type="button" @click="goLogin">去登录</button>
    </section>

    <template v-else>
      <section class="order-filter-panel">
        <div class="filter-tabs">
          <button
            v-for="option in statusOptions"
            :key="option.value"
            type="button"
            :class="['filter-tab', { active: statusFilter === option.value }]"
            @click="statusFilter = option.value"
          >
            {{ option.label }}
          </button>
        </div>
        <div class="user-nav">
          <button class="ghost-btn small" type="button" @click="loadOrders">刷新订单</button>
          <p v-if="feedback" class="feedback-message">{{ feedback }}</p>
        </div>
      </section>

      <section v-if="loading" class="empty-state">正在加载订单...</section>

      <section v-else-if="errorMessage" class="empty-state">{{ errorMessage }}</section>

      <section v-else-if="orders.length === 0" class="empty-state">
        暂无订单记录，去首页选择一个团购商品吧
      </section>

      <section v-else-if="filteredOrders.length === 0" class="empty-state">
        当前状态下暂无订单，可以切换筛选条件查看。
      </section>

      <section v-else class="orders-list">
        <article v-for="order in filteredOrders" :key="order.orderNo" class="order-record order-record-full">
          <div>
            <p class="record-label">订单号</p>
            <h2>{{ order.orderNo }}</h2>
            <p class="order-meta">
              <span>{{ order.createTime || '刚刚' }}</span>
              <span :class="['status-badge', statusClass(order.status)]">{{ statusText(order.status) }}</span>
            </p>
            <p>{{ order.receiverName }}，{{ order.receiverPhone }}</p>
            <p>{{ order.address }}</p>
            <p v-if="Number(order.couponDiscount || 0) > 0">优惠券：{{ order.couponName || '满100减20' }}</p>
          </div>

          <div class="order-items">
            <p class="record-label">商品明细</p>
            <div v-for="item in order.items" :key="item.id || item.goodsName" class="order-item-line">
              <span>{{ item.goodsName }}</span>
              <span>¥{{ money(item.price) }} x {{ item.quantity }}</span>
              <strong>¥{{ money(item.totalPrice) }}</strong>
            </div>
            <div class="order-total-note">
              <span>商品金额：¥{{ money(order.totalPrice) }}</span>
              <span>优惠金额：¥{{ money(order.couponDiscount) }}</span>
              <strong>实付：¥{{ money(order.payAmount || order.totalPrice) }}</strong>
            </div>
          </div>

          <div class="record-actions">
            <strong class="record-price">¥{{ money(order.payAmount || order.totalPrice) }}</strong>
            <button
              v-if="Number(order.status) === 1"
              class="ghost-btn small danger-btn"
              type="button"
              :disabled="cancelingId === order.id"
              @click="cancelOrder(order)"
            >
              {{ cancelingId === order.id ? '取消中...' : '取消订单' }}
            </button>
          </div>
        </article>
      </section>
    </template>
  </main>
</template>
