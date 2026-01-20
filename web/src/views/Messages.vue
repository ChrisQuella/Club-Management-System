<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的消息</span>
          <el-button type="primary" @click="handleMarkAllRead" :disabled="unreadCount === 0">
            全部已读
          </el-button>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-change="fetchData">
        <el-tab-pane label="全部消息" name="all" />
        <el-tab-pane label="系统通知" name="0" />
        <el-tab-pane label="申请通知" name="1" />
        <el-tab-pane label="审批结果" name="2" />
        <el-tab-pane label="活动通知" name="3" />
      </el-tabs>

      <div class="message-list" v-loading="loading">
        <div v-for="msg in tableData" :key="msg.id" class="message-item" :class="{ unread: msg.isRead === 0 }" @click="handleRead(msg)">
          <div class="message-icon">
            <el-icon v-if="msg.type === 0"><Bell /></el-icon>
            <el-icon v-else-if="msg.type === 1"><Document /></el-icon>
            <el-icon v-else-if="msg.type === 2"><CircleCheck /></el-icon>
            <el-icon v-else><Calendar /></el-icon>
          </div>
          <div class="message-content">
            <div class="message-title">{{ msg.title }}</div>
            <div class="message-text">{{ msg.content }}</div>
            <div class="message-time">{{ msg.createTime }}</div>
          </div>
          <el-button type="danger" link @click.stop="handleDelete(msg)">删除</el-button>
        </div>
        <el-empty v-if="tableData.length === 0" description="暂无消息" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMessagePage, markMessageRead, markAllRead, deleteMessage, getUnreadCount } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const unreadCount = computed(() => userStore.unreadCount)

const loading = ref(false)
const tableData = ref([])
const activeTab = ref('all')

onMounted(() => fetchData())

const fetchData = async () => {
  loading.value = true
  try {
    const params = { pageIndex: 1, pageSize: 100 }
    if (activeTab.value !== 'all') {
      params.type = parseInt(activeTab.value)
    }
    const res = await getMessagePage(params)
    tableData.value = res.data?.data || []
  } finally {
    loading.value = false
  }
}

const handleRead = async (msg) => {
  if (msg.isRead === 0) {
    await markMessageRead(msg.id)
    msg.isRead = 1
    refreshUnreadCount()
  }
}

const handleMarkAllRead = async () => {
  await markAllRead()
  tableData.value.forEach(m => m.isRead = 1)
  refreshUnreadCount()
  ElMessage.success('已全部标记为已读')
}

const handleDelete = async (msg) => {
  await ElMessageBox.confirm('确定要删除该消息吗？', '提示', { type: 'warning' })
  await deleteMessage(msg.id)
  ElMessage.success('删除成功')
  fetchData()
  refreshUnreadCount()
}

const refreshUnreadCount = async () => {
  const res = await getUnreadCount()
  userStore.setUnreadCount(res.data || 0)
}
</script>

<style scoped lang="scss">
.page-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.message-list {
  min-height: 300px;
}

.message-item {
  display: flex;
  align-items: flex-start;
  padding: 15px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.3s;

  &:hover {
    background: #fafafa;
  }

  &.unread {
    background: #fff8f0;
    .message-title {
      font-weight: 600;
    }
  }
}

.message-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #f7971e 0%, #ffd200 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-right: 15px;
  flex-shrink: 0;
}

.message-content {
  flex: 1;
}

.message-title {
  font-size: 15px;
  color: #333;
  margin-bottom: 5px;
}

.message-text {
  font-size: 13px;
  color: #666;
  margin-bottom: 5px;
}

.message-time {
  font-size: 12px;
  color: #999;
}
</style>
