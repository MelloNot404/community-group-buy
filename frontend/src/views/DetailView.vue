<script setup>
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import request from '@/api/request'
import { useCartStore } from '@/stores/cart'
import { useOrderStore } from '@/stores/order'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const orderStore = useOrderStore()
const loading = ref(true)
const groupBuy = ref(null)
const goods = ref(null)
const quantity = ref(1)
const message = ref('')

const groupPrice = computed(() => Number(groupBuy.value?.groupPrice || 0))
const originPrice = computed(() => Number(goods.value?.price || 0))
const totalPrice = computed(() => groupPrice.value * quantity.value)
const discountRate = computed(() => {
  if (!originPrice.value || !groupPrice.value) {
    return '团购专享'
  }
  return `${((groupPrice.value / originPrice.value) * 10).toFixed(1)} 折`
})
const currentItem = computed(() => {
  if (!goods.value || !groupBuy.value) {
    return null
  }
  return {
    id: groupBuy.value.id,
    goodsId: goods.value.id,
    name: goods.value.name,
    imgUrl: goods.value.imgUrl,
    description: goods.value.description,
    price: originPrice.value,
    groupPrice: groupPrice.value,
    stock: goods.value.stock,
    startTime: groupBuy.value.startTime,
    endTime: groupBuy.value.endTime
  }
})

const stockStatus = computed(() => {
  const stock = Number(goods.value?.stock || 0)
  if (stock <= 0) {
    return '暂时售罄'
  }
  if (stock <= 5) {
    return `库存紧张 · 剩余 ${stock}`
  }
  return `现货充足 · 库存 ${stock}`
})

async function loadDetail() {
  loading.value = true
  try {
    const groupRes = await request.get(`/groupBuy/get/${route.params.id}`)
    groupBuy.value = groupRes.data.data.info
    const goodsRes = await request.get(`/goods/get/${groupBuy.value.goodsId}`)
    goods.value = goodsRes.data.data.info
  } finally {
    loading.value = false
  }
}

function changeQuantity(delta) {
  const next = quantity.value + delta
  const stock = goods.value?.stock || 1
  quantity.value = Math.min(Math.max(next, 1), stock)
}

function addToCart() {
  if (!currentItem.value) {
    return
  }
  const result = cartStore.addItem(currentItem.value, quantity.value)
  message.value = result.message || '已加入购物车'
}

function buyNow() {
  if (!currentItem.value) {
    return
  }
  if (Number(currentItem.value.stock || 0) <= 0) {
    message.value = '库存不足，暂时不能购买'
    return
  }
  orderStore.setOrder(currentItem.value, quantity.value)
  router.push('/confirm-order')
}

onMounted(loadDetail)
</script>

<template>
  <main class="front-page">
    <RouterLink class="back-link" to="/">返回团购列表</RouterLink>

    <section v-if="loading" class="empty-state">正在加载商品详情...</section>

    <section v-else-if="goods && groupBuy" class="detail-layout">
      <div class="detail-cover">
        <img v-if="goods.imgUrl" :src="goods.imgUrl" :alt="goods.name" />
        <span v-else>{{ goods.name.slice(0, 2) }}</span>
        <em class="goods-badge">{{ discountRate }}</em>
      </div>

      <div class="detail-info">
        <p class="eyebrow">限时团购</p>
        <h1>{{ goods.name }}</h1>
        <p class="detail-desc">{{ goods.description }}</p>

        <div class="detail-highlights">
          <div class="detail-chip">
            <span>库存状态</span>
            <strong>{{ stockStatus }}</strong>
          </div>
          <div class="detail-chip">
            <span>购买数量</span>
            <strong>{{ quantity }} 件</strong>
          </div>
        </div>

        <div class="detail-price">
          <strong>￥{{ groupPrice.toFixed(2) }}</strong>
          <del>￥{{ originPrice.toFixed(2) }}</del>
          <span>{{ discountRate }}</span>
        </div>

        <dl class="time-list">
          <div>
            <dt>开始时间</dt>
            <dd>{{ groupBuy.startTime }}</dd>
          </div>
          <div>
            <dt>结束时间</dt>
            <dd>{{ groupBuy.endTime }}</dd>
          </div>
        </dl>

        <div class="quantity-row">
          <span>购买数量</span>
          <button type="button" @click="changeQuantity(-1)">-</button>
          <strong>{{ quantity }}</strong>
          <button type="button" @click="changeQuantity(1)">+</button>
        </div>

        <div class="summary-row">
          <span>当前合计</span>
          <strong>￥{{ totalPrice.toFixed(2) }}</strong>
        </div>

        <p v-if="message" class="form-message">{{ message }}</p>
        <div class="button-row">
          <button class="ghost-btn wide" type="button" @click="addToCart">加入购物车</button>
          <button class="primary-btn wide" type="button" @click="buyNow">去确认订单</button>
        </div>
      </div>
    </section>

    <section v-else class="empty-state">商品不存在或已下架</section>
  </main>
</template>
