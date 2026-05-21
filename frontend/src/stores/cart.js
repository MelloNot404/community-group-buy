import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import request from '@/api/request'

const CART_KEY = 'community-group-buy-cart'

function loadCart() {
  try {
    return JSON.parse(localStorage.getItem(CART_KEY) || '[]')
  } catch {
    return []
  }
}

function saveCart(items) {
  localStorage.setItem(CART_KEY, JSON.stringify(items))
}

export const useCartStore = defineStore('cart', () => {
  const items = ref(loadCart())

  const itemCount = computed(() => {
    return items.value.reduce((sum, item) => sum + Number(item.quantity || 0), 0)
  })

  const totalPrice = computed(() => {
    return items.value.reduce((sum, item) => {
      return sum + Number(item.groupPrice || 0) * Number(item.quantity || 0)
    }, 0)
  })

  const unavailableItems = computed(() => {
    return items.value.filter((item) => {
      const stock = Number(item.stock || 0)
      const quantity = Number(item.quantity || 0)
      return stock <= 0 || quantity <= 0 || quantity > stock
    })
  })

  const hasUnavailableItems = computed(() => unavailableItems.value.length > 0)

  function persist() {
    saveCart(items.value)
  }

  function addItem(groupBuy, count = 1) {
    const quantity = Math.max(Number(count || 1), 1)
    const stock = Number(groupBuy.stock || 0)
    if (stock <= 0) {
      return {
        ok: false,
        message: `${groupBuy.name || '商品'}库存不足，暂时不能加入购物车`
      }
    }
    const exist = items.value.find((item) => item.id === groupBuy.id)
    if (exist) {
      const nextQuantity = Number(exist.quantity || 0) + quantity
      exist.stock = stock
      exist.quantity = Math.min(nextQuantity, stock)
      persist()
      if (nextQuantity > stock) {
        return {
          ok: false,
          message: `${exist.name}库存只有 ${stock} 件，购物车数量已调整`
        }
      }
    } else {
      items.value.push({
        id: groupBuy.id,
        goodsId: groupBuy.goodsId,
        name: groupBuy.name,
        imgUrl: groupBuy.imgUrl,
        description: groupBuy.description,
        price: Number(groupBuy.price || 0),
        groupPrice: Number(groupBuy.groupPrice || 0),
        stock,
        quantity: Math.min(quantity, stock)
      })
      persist()
      if (quantity > stock) {
        return {
          ok: false,
          message: `${groupBuy.name}库存只有 ${stock} 件，已按库存加入`
        }
      }
    }
    return {
      ok: true,
      message: `${groupBuy.name || '商品'}已加入购物车`
    }
  }

  function updateQuantity(id, quantity) {
    const item = items.value.find((cartItem) => cartItem.id === id)
    if (!item) {
      return { ok: false, message: '商品不存在' }
    }
    const stock = Number(item.stock || 0)
    if (stock <= 0) {
      item.quantity = 0
      persist()
      return { ok: false, message: `${item.name}已无库存` }
    }
    const target = Math.max(Number(quantity || 1), 1)
    item.quantity = Math.min(target, stock)
    persist()
    if (target > stock) {
      return { ok: false, message: `${item.name}库存只有 ${stock} 件` }
    }
    return { ok: true, message: '' }
  }

  function clearPurchased(purchasedItems) {
    const purchasedIds = new Set((purchasedItems || []).map((item) => item.id))
    items.value = items.value.filter((item) => !purchasedIds.has(item.id))
    persist()
  }

  async function refreshStock() {
    const changed = []
    const unavailable = []
    await Promise.all(items.value.map(async (item) => {
      const groupRes = await request.get(`/groupBuy/get/${item.id}`)
      const groupBuy = groupRes.data.data.info
      if (!groupBuy || groupBuy.status !== 1) {
        item.stock = 0
        item.quantity = 0
        unavailable.push(item)
        changed.push(item)
        return
      }
      const goodsRes = await request.get(`/goods/get/${groupBuy.goodsId}`)
      const goods = goodsRes.data.data.info
      const oldStock = Number(item.stock || 0)
      const stock = Number(goods?.stock || 0)
      item.goodsId = goods?.id || item.goodsId
      item.name = goods?.name || item.name
      item.imgUrl = goods?.imgUrl || item.imgUrl
      item.description = goods?.description || item.description
      item.price = Number(goods?.price || item.price || 0)
      item.groupPrice = Number(groupBuy.groupPrice || item.groupPrice || 0)
      item.stock = stock
      if (stock <= 0) {
        item.quantity = 0
        unavailable.push(item)
      } else if (Number(item.quantity || 0) > stock) {
        item.quantity = stock
        unavailable.push(item)
      }
      if (oldStock !== stock) {
        changed.push(item)
      }
    }))
    persist()
    return { changed, unavailable }
  }

  function removeItem(id) {
    items.value = items.value.filter((item) => item.id !== id)
    persist()
  }

  function clearCart() {
    items.value = []
    persist()
  }

  return {
    items,
    itemCount,
    totalPrice,
    unavailableItems,
    hasUnavailableItems,
    addItem,
    updateQuantity,
    removeItem,
    clearCart,
    clearPurchased,
    refreshStock
  }
})
