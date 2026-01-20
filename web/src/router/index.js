import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    component: () => import('../layout/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('../views/Users.vue'),
        meta: { title: '用户管理', icon: 'User', roles: [0] }
      },
      {
        path: 'team-types',
        name: 'TeamTypes',
        component: () => import('../views/TeamTypes.vue'),
        meta: { title: '社团类型', icon: 'Collection', roles: [0] }
      },
      {
        path: 'teams',
        name: 'Teams',
        component: () => import('../views/Teams.vue'),
        meta: { title: '社团管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'members',
        name: 'Members',
        component: () => import('../views/Members.vue'),
        meta: { title: '成员管理', icon: 'UserFilled' }
      },
      {
        path: 'activities',
        name: 'Activities',
        component: () => import('../views/Activities.vue'),
        meta: { title: '活动管理', icon: 'Calendar' }
      },
      {
        path: 'apply',
        name: 'Apply',
        component: () => import('../views/Apply.vue'),
        meta: { title: '申请管理', icon: 'Document' }
      },
      {
        path: 'notices',
        name: 'Notices',
        component: () => import('../views/Notices.vue'),
        meta: { title: '公告管理', icon: 'Bell' }
      },
      {
        path: 'messages',
        name: 'Messages',
        component: () => import('../views/Messages.vue'),
        meta: { title: '我的消息', icon: 'Message' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/Profile.vue'),
        meta: { title: '个人中心', icon: 'Setting' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/')
  } else {
    next()
  }
})

export default router
