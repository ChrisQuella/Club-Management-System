import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUserInfo } from '../api'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(null)
  const unreadCount = ref(0)

  const fetchUserInfo = async () => {
    try {
      const res = await getUserInfo()
      userInfo.value = res.data
      return res.data
    } catch (e) {
      return null
    }
  }

  const setUnreadCount = (count) => {
    unreadCount.value = count
  }

  const logout = () => {
    userInfo.value = null
    localStorage.removeItem('token')
  }

  return {
    userInfo,
    unreadCount,
    fetchUserInfo,
    setUnreadCount,
    logout
  }
})
