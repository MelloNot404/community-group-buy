<script setup>
import { computed, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import request from '@/api/request'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'

const cartStore = useCartStore()
const userStore = useUserStore()
const loading = ref(true)
const keyword = ref('')
const activeType = ref('')
const goodsList = ref([])
const groupBuyList = ref([])
const typeList = ref([])
const newsList = ref([])
const message = ref('')

const activeTypeName = computed(() => {
  if (!activeType.value) {
    return '全部分类'
  }
  return typeMap.value[activeType.value] || '当前分类'
})

const typeMap = computed(() => {
  const map = {}
  typeList.value.forEach((item) => {
    map[item.id] = item.name
  })
  return map
})

const goodsMap = computed(() => {
  const map = {}
  goodsList.value.forEach((item) => {
    map[item.id] = item
  })
  return map
})

const groupGoods = computed(() => {
  return groupBuyList.value
    .map((item) => {
      const goods = goodsMap.value[item.goodsId] || {}
      return {
        ...item,
        goods,
        name: goods.name || `商品 ${item.goodsId}`,
        typeName: typeMap.value[goods.typeId] || '未分类',
        price: Number(goods.price || 0),
        groupPrice: Number(item.groupPrice || 0),
        stock: goods.stock || 0,
        imgUrl: goods.imgUrl,
        description: goods.description || ''
      }
    })
    .filter((item) => {
      const matchKeyword = !keyword.value || item.name.includes(keyword.value)
      const matchType = !activeType.value || String(item.goods.typeId) === String(activeType.value)
      return matchKeyword && matchType && Number(item.status) === 1
    })
})

const featuredStats = computed(() => {
  const lowStockCount = groupGoods.value.filter((item) => Number(item.stock || 0) <= 5).length
  return [
    { label: '在售团购', value: groupGoods.value.length, tone: 'green' },
    { label: '商品分类', value: typeList.value.length, tone: 'warm' },
    { label: '社区资讯', value: newsList.value.length, tone: 'green' },
    { label: '紧张库存', value: lowStockCount, tone: 'warm' }
  ]
})

async function loadData() {
  loading.value = true
  try {
    const [goodsRes, groupRes, typeRes, newsRes] = await Promise.all([
      request.get('/goods/list', { params: { page: 1, limit: 100 } }),
      request.get('/groupBuy/list', { params: { page: 1, limit: 100, status: 1 } }),
      request.get('/goodsType/list', { params: { page: 1, limit: 100 } }),
      request.get('/communityInfo/list', { params: { page: 1, limit: 3 } })
    ])
    goodsList.value = goodsRes.data.data || []
    groupBuyList.value = groupRes.data.data || []
    typeList.value = typeRes.data.data || []
    newsList.value = newsRes.data.data || []
  } finally {
    loading.value = false
  }
}

async function logout() {
  await userStore.logout()
}

function addToCart(item) {
  const result = cartStore.addItem(item, 1)
  message.value = result.message || '已加入购物车'
  window.setTimeout(() => {
    message.value = ''
  }, 1600)
}

function discountText(item) {
  if (!item.price || !item.groupPrice) {
    return '团购价'
  }
  return `${((item.groupPrice / item.price) * 10).toFixed(1)} 折`
}

function stockText(stock) {
  const amount = Number(stock || 0)
  if (amount <= 0) {
    return '暂时售罄'
  }
  if (amount <= 5) {
    return '库存紧张'
  }
  return '社区直采'
}

function stockTone(stock) {
  const amount = Number(stock || 0)
  if (amount <= 0) {
    return 'soldout'
  }
  if (amount <= 5) {
    return 'tight'
  }
  return 'fresh'
}

onMounted(loadData)
</script>

<template>
  <main class="front-page">
    <section class="topbar">
      <div>
        <p class="eyebrow">社区团购</p>
        <h1>今日团购好物</h1>
      </div>
      <div class="user-nav">
        <span v-if="userStore.isLogin">你好，{{ userStore.displayName }}</span>
        <RouterLink class="admin-link" to="/cart">购物车 {{ cartStore.itemCount }}</RouterLink>
        <RouterLink class="admin-link" to="/my-orders">我的订单</RouterLink>
        <RouterLink class="admin-link" to="/profile">个人信息</RouterLink>
        <RouterLink class="admin-link" to="/coupons">优惠券</RouterLink>
        <button v-if="userStore.isLogin" type="button" class="ghost-btn small" @click="logout">退出</button>
        <RouterLink v-else class="admin-link" to="/login">登录</RouterLink>
      </div>
    </section>

    <section class="market-hero">
      <div class="market-copy">
        <p class="eyebrow">社区生鲜直达</p>
        <h2>把今天要买的菜、粮油和日用品，一次团好</h2>
        <p class="market-summary">
          适合社区居民下单、统一到自提点取货的轻量级团购平台。现在已经支持真实登录、购物车、下单、个人信息和固定优惠券使用。
        </p>
        <div class="market-actions">
          <RouterLink class="primary-btn" to="/cart">去购物车结算</RouterLink>
          <RouterLink class="ghost-btn small" to="/coupons">领取优惠券</RouterLink>
          <RouterLink class="ghost-btn small" to="/profile">维护个人信息</RouterLink>
        </div>
      </div>
      <div class="market-highlight">
        <div v-for="item in featuredStats" :key="item.label" :class="['market-stat', item.tone]">
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
        </div>
      </div>
    </section>

    <section class="toolbar">
      <input v-model.trim="keyword" type="text" placeholder="搜索商品名称" />
      <div class="toolbar-select">
        <select v-model="activeType">
          <option value="">全部分类</option>
          <option v-for="item in typeList" :key="item.id" :value="item.id">{{ item.name }}</option>
        </select>
      </div>
      <button type="button" @click="loadData">刷新</button>
    </section>

    <p v-if="message" class="form-message">{{ message }}</p>

    <section v-if="typeList.length" class="category-strip">
      <button
        type="button"
        :class="['category-pill', { active: activeType === '' }]"
        @click="activeType = ''"
      >
        全部
      </button>
      <button
        v-for="item in typeList"
        :key="item.id"
        type="button"
        :class="['category-pill', { active: String(activeType) === String(item.id) }]"
        @click="activeType = item.id"
      >
        {{ item.name }}
      </button>
    </section>

    <section v-if="newsList.length" class="news-band">
      <article v-for="item in newsList" :key="item.id">
        <p class="record-label">社区公告</p>
        <strong>{{ item.title }}</strong>
        <span>{{ item.content }}</span>
      </article>
    </section>

    <section v-if="loading" class="empty-state">正在加载团购商品...</section>

    <section v-else class="goods-section-head">
      <div>
        <p class="record-label">当前商品</p>
        <h2>{{ activeTypeName }} · {{ groupGoods.length }} 件可选</h2>
      </div>
      <p>支持搜索、分类筛选、加入购物车和直接购买。</p>
    </section>

    <section v-if="!loading" class="goods-grid">
      <article v-for="item in groupGoods" :key="item.id" class="goods-card">
        <div class="goods-cover">
          <img v-if="item.imgUrl" :src="item.imgUrl" :alt="item.name" />
          <span v-else class="goods-cover-fallback">{{ item.typeName.slice(0, 2) }}</span>
          <div class="goods-cover-overlay"></div>
          <em class="goods-badge">{{ discountText(item) }}</em>
        </div>
        <div class="goods-body">
          <div class="goods-meta">
            <span class="goods-tag">{{ item.typeName }}</span>
            <span :class="['goods-stock', stockTone(item.stock)]">{{ stockText(item.stock) }}</span>
          </div>
          <h2>{{ item.name }}</h2>
          <p class="goods-desc">{{ item.description }}</p>
          <div class="goods-card-footer">
            <div class="price-row goods-price-row">
              <div class="goods-price-main">
                <div class="goods-price-stack">
                  <span class="goods-price-label">团购到手价</span>
                  <strong>¥{{ item.groupPrice.toFixed(2) }}</strong>
                </div>
                <div class="goods-market-price">
                  <span>日常价</span>
                  <del>¥{{ item.price.toFixed(2) }}</del>
                </div>
              </div>
              <span class="goods-price-note">限时团购</span>
            </div>
            <div class="button-row goods-button-row">
              <button class="ghost-btn small goods-action-secondary" type="button" @click="addToCart(item)">
                加入购物车
              </button>
              <RouterLink class="primary-btn goods-action-primary" :to="`/detail/${item.id}`">立即购买</RouterLink>
            </div>
          </div>
        </div>
      </article>
    </section>

    <section v-if="!loading && groupGoods.length === 0" class="empty-state">
      暂无符合条件的团购商品
    </section>
  </main>
</template>
