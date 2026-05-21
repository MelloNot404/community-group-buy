import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import request from '@/api/request'

const HISTORY_KEY = 'community-group-buy-orders'

function loadHistory() {
  try {
    return JSON.parse(localStorage.getItem(HISTORY_KEY) || '[]')
  } catch {
    return []
  }
}

function saveHistory(list) {
  localStorage.setItem(HISTORY_KEY, JSON.stringify(list))
}

export const useOrderStore = defineStore('order', () => {
  const selectedGroupBuy = ref(null)
  const selectedItems = ref([])
  const quantity = ref(1)
  const orderResult = ref(null)
  const orderHistory = ref(loadHistory())

  const totalPrice = computed(() => {
    return selectedItems.value.reduce((sum, item) => {
      return sum + Number(item.groupPrice || 0) * Number(item.quantity || 0)
    }, 0)
  })

  function setOrder(groupBuy, count = 1) {
    const orderItem = {
      ...groupBuy,
      quantity: Number(count || 1)
    }
    selectedGroupBuy.value = groupBuy
    selectedItems.value = [orderItem]
    quantity.value = orderItem.quantity
    orderResult.value = null
  }

  function setOrderItems(items) {
    selectedGroupBuy.value = null
    selectedItems.value = items.map((item) => ({
      ...item,
      quantity: Number(item.quantity || 1)
    }))
    quantity.value = selectedItems.value[0]?.quantity || 1
    orderResult.value = null
  }

  function clearOrder() {
    selectedGroupBuy.value = null
    selectedItems.value = []
    quantity.value = 1
    orderResult.value = null
  }

  function clearHistory() {
    orderHistory.value = []
    saveHistory(orderHistory.value)
  }

  async function submitOrder(payload) {
    if (selectedItems.value.length === 0) {
      return null
    }
    const res = await request.post('/front/orders/submit', {
      items: selectedItems.value.map((item) => ({
        groupBuyId: item.id,
        quantity: String(item.quantity)
      })),
      receiverName: payload.receiverName,
      receiverPhone: payload.receiverPhone,
      address: payload.address,
      couponSelected: Boolean(payload.couponSelected)
    })
    if (res.data.code !== 200) {
      throw new Error(res.data.msg || '提交订单失败')
    }
    orderResult.value = {
      orderNo: res.data.data.orderNo,
      receiver: {
        receiverName: payload.receiverName,
        receiverPhone: payload.receiverPhone,
        address: payload.address
      },
      items: selectedItems.value,
      totalPrice: Number(res.data.data.totalPrice),
      couponDiscount: Number(res.data.data.couponDiscount || 0),
      payAmount: Number(res.data.data.payAmount || res.data.data.totalPrice || 0),
      couponSelected: Boolean(payload.couponSelected),
      createTime: new Date().toLocaleString(),
      status: '已支付'
    }
    orderHistory.value = [orderResult.value, ...orderHistory.value].slice(0, 20)
    saveHistory(orderHistory.value)
    return orderResult.value
  }

  return {
    selectedGroupBuy,
    selectedItems,
    quantity,
    totalPrice,
    orderResult,
    orderHistory,
    setOrder,
    setOrderItems,
    clearOrder,
    clearHistory,
    submitOrder
  }
})
