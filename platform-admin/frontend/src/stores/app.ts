import { defineStore } from 'pinia'
import { ref } from 'vue'

/** 全局 UI 状态：侧边栏折叠、待审数量、页面加载态。 */
export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref(false)
  const pendingAudit = ref(0)
  const pageLoading = ref(false)

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function setPendingAudit(count: number) {
    pendingAudit.value = count
  }

  function setLoading(value: boolean) {
    pageLoading.value = value
  }

  return { sidebarCollapsed, pendingAudit, pageLoading, toggleSidebar, setPendingAudit, setLoading }
})
