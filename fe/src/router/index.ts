import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      // 进入系统默认落到登录页（首次访问 /）
      path: '/',
      redirect: '/login'
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/Login.vue'),
      meta: { title: '登录' }
    },
    {
      // 登录后进入后台布局
      path: '/app',
      component: () => import('../views/Layout.vue'),
      redirect: '/app/home',
      children: [
        {
          path: 'home',
          name: 'Home',
          component: () => import('../views/Home.vue'),
          meta: { title: '系统首页' }
        },
        {
          path: 'accidents',
          name: 'Accidents',
          component: () => import('../views/Accidents.vue'),
          meta: { title: '事故信息管理' }
        },
        {
          path: 'monitoring',
          name: 'Monitoring',
          component: () => import('../views/Monitoring.vue'),
          meta: { title: '监测数据管理' }
        },
        {
          path: 'realtime',
          name: 'Realtime',
          component: () => import('../views/RealtimeOverview.vue'),
          meta: { title: '实时监测' }
        },
        {
          path: 'realtime/:id',
          name: 'RealtimeDetail',
          component: () => import('../views/RealtimeMonitoring.vue'),
          meta: { title: '实时监测详情' }
        },
        {
          path: 'personnel',
          name: 'Personnel',
          component: () => import('../views/Personnel.vue'),
          meta: { title: '人员管理' }
        },
        {
          path: 'coalmines',
          name: 'CoalMines',
          component: () => import('../views/CoalMines.vue'),
          meta: { title: '煤矿信息管理' }
        },
        {
          path: 'safety',
          name: 'Safety',
          component: () => import('../views/Safety.vue'),
          meta: { title: '安全检查管理' }
        },
        {
          path: 'users',
          name: 'Users',
          component: () => import('../views/Users.vue'),
          meta: { title: '用户管理' }
        },
        {
          path: 'evaluation',
          name: 'Evaluation',
          component: () => import('../views/Evaluation.vue'),
          meta: { title: '算法对比评估' }
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/login'
    }
  ]
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  document.title = (to.meta.title as string) || '煤矿事故管理系统'
  let token = localStorage.getItem('token')
  const user = localStorage.getItem('user')

  // token/user 任一缺失，视为未登录，避免出现假登录态
  if (!token || !user) {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    token = null
  }

  // 未登录：除 login 外一律去 login，并记录来源用于登录后回跳
  if (to.path !== '/login' && !token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
  } else {
    // 已登录：如果还停留在 login，则跳到后台首页或回跳地址
    if (to.path === '/login' && token) {
      const redirect = typeof to.query.redirect === 'string' ? to.query.redirect : '/app/home'
      next(redirect)
      return
    }
    next()
  }
})

export default router
