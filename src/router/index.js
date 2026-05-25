import { createRouter, createWebHistory } from 'vue-router'

// 1. 先定义路由规则
const routes = [
  { 
    path: '/', 
    component: () => import('../views/login/index.vue') 
  },
  { 
    path: '/admin', 
    component: () => import('../views/admin/AdminLayout.vue'), 
    children: [
      { path: 'dashboard', component: () => import('../views/admin/Dashboard.vue') }
    ]
  },
  // 🌟 新增：车主端路由
  { 
    path: '/client', 
    component: () => import('../views/client/index.vue') 
  },
  // 🌟 新增：电站商家端路由 (以防你以后测试)
  { 
    path: '/merchant', 
    component: () => import('../views/merchant/index.vue') 
  },
  { 
    path: '/admin', 
    component: () => import('../views/admin/AdminLayout.vue'), 
    children: [
      { path: 'dashboard', component: () => import('../views/admin/Dashboard.vue') },
      // 🌟 新增这一行：将 /admin/pile 映射到你刚建的文件
      { path: 'pile', component: () => import('../views/admin/Pile.vue') } 
    ]
  },
  
  

]

// 2. 创建路由实例 (必须在守卫之前！)
const router = createRouter({
  history: createWebHistory(),
  routes
})

// 3. 设置路由守卫 (保安放后面)
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  // 如果去的是登录页，直接放行
  if (to.path === '/') {
    next()
  } else {
    // 如果去的是其他页面（比如后台），必须检查 token
    if (!token) {
      next('/') // 没令牌？滚回登录页
    } else {
      next() // 有令牌，放行
    }
  }
})


export default router