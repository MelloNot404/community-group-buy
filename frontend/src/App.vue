<script setup>
import { onMounted } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

onMounted(() => {
  userStore.loadCurrentUser()
})
</script>

<template>
  <RouterView />
</template>
