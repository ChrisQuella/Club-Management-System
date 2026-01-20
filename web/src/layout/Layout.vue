<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <div class="logo">
        <span v-if="!isCollapse">社团管理系统</span>
        <span v-else>社</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        router
        class="layout-menu"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        
        <template v-if="userInfo?.type === 0">
          <el-menu-item index="/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/team-types">
            <el-icon><Collection /></el-icon>
            <span>社团类型</span>
          </el-menu-item>
        </template>
        
        <el-menu-item index="/teams">
          <el-icon><OfficeBuilding /></el-icon>
          <span>社团管理</span>
        </el-menu-item>
        
        <el-menu-item index="/members">
          <el-icon><UserFilled /></el-icon>
          <span>成员管理</span>
        </el-menu-item>
        
        <el-menu-item index="/activities">
          <el-icon><Calendar /></el-icon>
          <span>活动管理</span>
        </el-menu-item>
        
        <el-menu-item index="/apply">
          <el-icon><Document /></el-icon>
          <span>申请管理</span>
        </el-menu-item>
        
        <el-menu-item index="/notices">
          <el-icon><Bell /></el-icon>
          <span>公告管理</span>
        </el-menu-item>
        
        <el-menu-item index="/messages">
          <el-icon><Message /></el-icon>
          <span>我的消息</span>
          <el-badge v-if="unreadCount > 0" :value="unreadCount" class="msg-badge" />
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <!-- 顶部栏 -->
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="msg-icon">
            <el-icon @click="$router.push('/messages')"><Bell /></el-icon>
          </el-badge>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userInfo?.avatar ? `/association/file/view/${userInfo.avatar}` : ''">
                {{ userInfo?.name?.charAt(0) }}
              </el-avatar>
              <span class="user-name">{{ userInfo?.name }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区 -->
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../stores/user'
import { logout as apiLogout, getUnreadCount } from '../api'

const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)

const userInfo = computed(() => userStore.userInfo)
const unreadCount = computed(() => userStore.unreadCount)

onMounted(async () => {
  await userStore.fetchUserInfo()
  fetchUnreadCount()
  // 定时刷新未读消息数
  setInterval(fetchUnreadCount, 30000)
})

const fetchUnreadCount = async () => {
  try {
    const res = await getUnreadCount()
    userStore.setUnreadCount(res.data || 0)
  } catch (e) {}
}

const handleCommand = async (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      type: 'warning'
    })
    await apiLogout()
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}
</script>

<style scoped lang="scss">
.layout-container {
  height: 100vh;
}

.layout-aside {
  background: #fff;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);
  transition: width 0.3s;
  overflow: hidden;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 600;
  background: linear-gradient(135deg, #f7971e 0%, #ffd200 100%);
  color: #fff;
}

.layout-menu {
  border-right: none;
  
  .el-menu-item {
    margin: 4px 8px;
    border-radius: 8px;
    
    &.is-active {
      background: linear-gradient(135deg, #f7971e 0%, #ffd200 100%);
      color: #fff;
    }
  }
}

.msg-badge {
  margin-left: 10px;
}

.layout-header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #666;
  &:hover {
    color: #f7971e;
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.msg-icon {
  cursor: pointer;
  font-size: 20px;
  color: #666;
  &:hover {
    color: #f7971e;
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.user-name {
  color: #333;
}

.layout-main {
  background: #f5f7fa;
  padding: 20px;
}
</style>
