import Vue from 'vue'
import VueRouter from 'vue-router'
import { getToken } from '@/utils/auth'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    component: () => import('@/views/layout/Index.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('@/views/home/Index.vue') },
      { path: 'category/:id?', name: 'Category', component: () => import('@/views/category/Index.vue') },
      { path: 'product/:id', name: 'Product', component: () => import('@/views/product/Index.vue') },
      { path: 'cart', name: 'Cart', component: () => import('@/views/cart/Index.vue'), meta: { auth: true } },
      { path: 'order', name: 'OrderList', component: () => import('@/views/order/List.vue'), meta: { auth: true } },
      { path: 'order/:id', name: 'OrderDetail', component: () => import('@/views/order/Detail.vue'), meta: { auth: true } },
      { path: 'order/return/:id', name: 'ReturnApply', component: () => import('@/views/order/ReturnApply.vue'), meta: { auth: true } },
      { path: 'user', name: 'Profile', component: () => import('@/views/user/Profile.vue'), meta: { auth: true } },
      { path: 'user/address', name: 'Address', component: () => import('@/views/user/Address.vue'), meta: { auth: true } },
      { path: 'pay/:orderId', name: 'Pay', component: () => import('@/views/pay/Index.vue'), meta: { auth: true } }
    ]
  },
  { path: '/login', name: 'Login', component: () => import('@/views/user/Login.vue') },
  { path: '/register', name: 'Register', component: () => import('@/views/user/Register.vue') }
]

const router = new VueRouter({
  mode: 'history',
  routes
})

router.beforeEach((to, from, next) => {
  if (to.meta.auth && !getToken()) {
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && getToken()) {
    next('/')
  } else {
    next()
  }
})

export default router
