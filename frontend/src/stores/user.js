import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import request from '@/api/request'

export const useUserStore = defineStore('user', () => {
  const currentUser = ref(null)
  const loading = ref(false)
  const coupons = ref([])

  const isLogin = computed(() => !!currentUser.value)
  const displayName = computed(() => {
    return currentUser.value?.realName || currentUser.value?.username || ''
  })

  async function loadCurrentUser() {
    loading.value = true
    try {
      const res = await request.get('/front/user/current')
      currentUser.value = res.data.code === 200 ? res.data.data.user : null
    } catch {
      currentUser.value = null
    } finally {
      loading.value = false
    }
  }

  async function login(form) {
    const res = await request.post('/front/user/login', form)
    if (res.data.code !== 200) {
      throw new Error(res.data.msg || '登录失败')
    }
    currentUser.value = res.data.data.user
    return currentUser.value
  }

  async function register(form) {
    const res = await request.post('/front/user/register', form)
    if (res.data.code !== 200) {
      throw new Error(res.data.msg || '注册失败')
    }
    return res.data
  }

  async function logout() {
    await request.get('/front/user/logout')
    currentUser.value = null
    coupons.value = []
  }

  async function updateProfile(form) {
    const res = await request.post('/front/user/profile', form)
    if (res.data.code !== 200) {
      throw new Error(res.data.msg || '保存失败')
    }
    currentUser.value = res.data.data.user
    return currentUser.value
  }

  async function loadCoupons() {
    if (!currentUser.value) {
      coupons.value = []
      return coupons.value
    }
    const res = await request.get('/front/user/coupons')
    if (res.data.code !== 200) {
      throw new Error(res.data.msg || '获取优惠券失败')
    }
    coupons.value = res.data.data.coupons || []
    return coupons.value
  }

  async function receiveCoupon() {
    const res = await request.post('/front/user/coupons/receive')
    if (res.data.code !== 200) {
      throw new Error(res.data.msg || '领取优惠券失败')
    }
    coupons.value = res.data.data.coupons || []
    if (currentUser.value) {
      currentUser.value = {
        ...currentUser.value,
        couponStatus: 1
      }
    }
    return coupons.value
  }

  return {
    currentUser,
    coupons,
    loading,
    isLogin,
    displayName,
    loadCurrentUser,
    login,
    register,
    logout,
    updateProfile,
    loadCoupons,
    receiveCoupon
  }
})
