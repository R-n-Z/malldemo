# MALL 桌面端商城 — 实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 从零搭建一个 Vue 2 + Element UI 桌面端商城前端，端口 8090，完全复用 mall-portal(8085) 后端 API

**Architecture:** Vue 2.6 + Element UI + Vue Router + Vuex + Axios 标准 SPA。顶栏(搜索+购物车+用户) + 左侧分类栏 + 内容区(1200px居中) + 底栏的四区布局。所有 API 通过 devServer proxy 转发到 mall-portal:8085。

**Tech Stack:** Vue 2.6, Element UI 2.x, Vue Router 3.x, Vuex 3.x, Axios, Sass, Vue CLI 4.x

---

### Task 1: 项目脚手架初始化

**Files:**
- Create: `mall-web-desktop/package.json`
- Create: `mall-web-desktop/vue.config.js`
- Create: `mall-web-desktop/public/index.html`
- Create: `mall-web-desktop/src/main.js`
- Create: `mall-web-desktop/src/App.vue`
- Create: `mall-web-desktop/src/styles/variables.scss`
- Create: `mall-web-desktop/src/styles/global.scss`
- Create: `mall-web-desktop/src/styles/element-variables.scss`

- [ ] **Step 1: 创建项目目录和 package.json**

```bash
mkdir -p D:/DownLoad/malldemo-python/mall-web-desktop/public
mkdir -p D:/DownLoad/malldemo-python/mall-web-desktop/src/styles
```

```json
{
  "name": "mall-web-desktop",
  "version": "1.0.0",
  "description": "MALL电商桌面端商城",
  "scripts": {
    "dev": "vue-cli-service serve --port 8090",
    "build": "vue-cli-service build"
  },
  "dependencies": {
    "vue": "^2.6.14",
    "vue-router": "^3.5.3",
    "vuex": "^3.6.2",
    "axios": "^0.27.2",
    "element-ui": "^2.15.14",
    "core-js": "^3.8.0"
  },
  "devDependencies": {
    "@vue/cli-service": "^4.5.19",
    "vue-template-compiler": "^2.6.14",
    "sass": "^1.63.0",
    "sass-loader": "^10.4.0"
  }
}
```

- [ ] **Step 2: 创建 vue.config.js**

```javascript
module.exports = {
  devServer: {
    port: 8090,
    host: '0.0.0.0',
    proxy: {
      '/sso':       { target: 'http://localhost:8085', changeOrigin: true },
      '/home':      { target: 'http://localhost:8085', changeOrigin: true },
      '/product':   { target: 'http://localhost:8085', changeOrigin: true },
      '/cart':      { target: 'http://localhost:8085', changeOrigin: true },
      '/order':     { target: 'http://localhost:8085', changeOrigin: true },
      '/return':    { target: 'http://localhost:8085', changeOrigin: true },
      '/member':    { target: 'http://localhost:8085', changeOrigin: true },
      '/alipay':    { target: 'http://localhost:8085', changeOrigin: true },
      '/chat':      { target: 'http://localhost:8085', changeOrigin: true },
      '/api/chat':  { target: 'http://localhost:9900',  changeOrigin: true }
    }
  }
}
```

- [ ] **Step 3: 创建 public/index.html**

```html
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="utf-8">
  <meta http-equiv="X-UA-Compatible" content="IE=edge">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>MALL商城</title>
</head>
<body>
  <div id="app"></div>
</body>
</html>
```

- [ ] **Step 4: 创建 src/main.js**

```javascript
import Vue from 'vue'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import App from './App.vue'
import router from './router'
import store from './store'
import './styles/global.scss'

Vue.use(ElementUI)
Vue.config.productionTip = false

new Vue({
  router,
  store,
  render: h => h(App)
}).$mount('#app')
```

- [ ] **Step 5: 创建 src/App.vue**

```vue
<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script>
export default {
  name: 'App'
}
</script>
```

- [ ] **Step 6: 创建样式文件**

`src/styles/variables.scss`:
```scss
$primary-color: #409EFF;
$text-color: #303133;
$text-light: #909399;
$border-color: #DCDFE6;
$bg-color: #F5F7FA;
$max-width: 1200px;
$header-height: 60px;
$sidebar-width: 220px;
```

`src/styles/global.scss`:
```scss
@import './variables.scss';

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: "Helvetica Neue", Helvetica, "PingFang SC", "Microsoft YaHei", Arial, sans-serif;
  color: $text-color;
  background: $bg-color;
}

a {
  text-decoration: none;
  color: $text-color;
}

.container {
  max-width: $max-width;
  margin: 0 auto;
  padding: 20px;
}
```

- [ ] **Step 7: 安装依赖并验证启动**

```bash
cd D:/DownLoad/malldemo-python/mall-web-desktop
npm install --legacy-peer-deps
```

创建占位路由和 store 后启动：

```bash
npm run dev
```

检查 http://localhost:8090 返回 200。

- [ ] **Step 8: 提交**

```bash
git add mall-web-desktop/
git commit -m "feat: init mall-web-desktop scaffold (Vue 2 + Element UI)"
```

---

### Task 2: 路由 + Vuex + API 请求层

**Files:**
- Create: `src/router/index.js`
- Create: `src/store/index.js`
- Create: `src/store/modules/user.js`
- Create: `src/store/modules/cart.js`
- Create: `src/store/modules/chat.js`
- Create: `src/api/request.js`
- Create: `src/utils/auth.js`

- [ ] **Step 1: 创建 src/utils/auth.js**

```javascript
const TOKEN_KEY = 'mall_desktop_token'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
}
```

- [ ] **Step 2: 创建 src/api/request.js**

```javascript
import axios from 'axios'
import { getToken, removeToken } from '@/utils/auth'
import { Message } from 'element-ui'

const request = axios.create({
  baseURL: '/',
  timeout: 15000
})

request.interceptors.request.use(config => {
  const token = getToken()
  if (token) {
    config.headers['Authorization'] = `Bearer ${token}`
  }
  return config
}, error => Promise.reject(error))

request.interceptors.response.use(response => {
  const res = response.data
  if (res.code === 401) {
    removeToken()
    window.location.href = '/login'
    return Promise.reject(new Error('登录已过期'))
  }
  if (res.code !== 200 && res.code !== undefined) {
    Message.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || 'Error'))
  }
  return res
}, error => {
  Message.error('网络错误，请稍后重试')
  return Promise.reject(error)
})

export default request
```

- [ ] **Step 3: 创建 Vuex 模块**

`src/store/modules/user.js`:
```javascript
import { getToken, setToken, removeToken } from '@/utils/auth'
import request from '@/api/request'

export default {
  namespaced: true,
  state: {
    token: getToken() || '',
    userInfo: {}
  },
  mutations: {
    SET_TOKEN(state, token) { state.token = token },
    SET_USER(state, info) { state.userInfo = info },
    CLEAR(state) { state.token = ''; state.userInfo = {} }
  },
  actions: {
    async login({ commit }, { username, password }) {
      const res = await request.post('/sso/login', { username, password })
      const token = res.data.token
      setToken(token)
      commit('SET_TOKEN', token)
      return token
    },
    async register({ commit }, data) {
      return await request.post('/sso/register', data)
    },
    async getUserInfo({ commit, state }) {
      const res = await request.get('/member/info')
      commit('SET_USER', res.data)
      return res.data
    },
    logout({ commit }) {
      removeToken()
      commit('CLEAR')
    }
  }
}
```

`src/store/modules/cart.js`:
```javascript
import request from '@/api/request'

export default {
  namespaced: true,
  state: {
    items: [],
    totalCount: 0,
    totalPrice: 0
  },
  mutations: {
    SET_ITEMS(state, items) {
      state.items = items
      state.totalCount = items.reduce((s, i) => s + i.quantity, 0)
      state.totalPrice = items.reduce((s, i) => s + i.price * i.quantity, 0)
    }
  },
  actions: {
    async fetchCart({ commit }) {
      const res = await request.get('/cart/list')
      commit('SET_ITEMS', res.data || [])
    },
    async addItem({ dispatch }, { productId, skuId, quantity }) {
      await request.post('/cart/add', { productId, skuId, quantity })
      await dispatch('fetchCart')
    },
    async removeItem({ dispatch }, cartItemId) {
      await request.post('/cart/delete', { cartItemId })
      await dispatch('fetchCart')
    },
    async updateQuantity({ dispatch }, { cartItemId, quantity }) {
      await request.post('/cart/update', { cartItemId, quantity })
      await dispatch('fetchCart')
    },
    async clearCart({ commit }) {
      commit('SET_ITEMS', [])
    }
  }
}
```

`src/store/modules/chat.js`:
```javascript
import request from '@/api/request'

export default {
  namespaced: true,
  state: { sessionId: null, messages: [], unreadCount: 0 },
  mutations: {
    SET_SESSION(state, id) { state.sessionId = id },
    SET_MESSAGES(state, msgs) { state.messages = msgs },
    ADD_MESSAGE(state, msg) { state.messages.push(msg) },
    SET_UNREAD(state, n) { state.unreadCount = n }
  },
  actions: {
    async createSession({ commit }, productId) {
      const res = await request.post('/chat/session/create', { productId })
      commit('SET_SESSION', res.data.id)
      return res.data
    },
    async sendMessage({ commit, state }, content) {
      if (!state.sessionId) return
      const res = await request.post('/chat/send', { sessionId: state.sessionId, content })
      commit('ADD_MESSAGE', res.data)
      return res.data
    },
    async fetchMessages({ commit }, sessionId) {
      const res = await request.get(`/chat/messages/${sessionId}`)
      commit('SET_MESSAGES', res.data || [])
    }
  }
}
```

`src/store/index.js`:
```javascript
import Vue from 'vue'
import Vuex from 'vuex'
import user from './modules/user'
import cart from './modules/cart'
import chat from './modules/chat'

Vue.use(Vuex)

export default new Vuex.Store({
  modules: { user, cart, chat }
})
```

- [ ] **Step 4: 创建 src/router/index.js**

```javascript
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
      { path: 'user', name: 'User', component: () => import('@/views/user/Profile.vue'), meta: { auth: true } },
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
  } else if (to.path === '/login' && getToken()) {
    next('/')
  } else {
    next()
  }
})

export default router
```

- [ ] **Step 5: 提交**

```bash
git add mall-web-desktop/src/router mall-web-desktop/src/store mall-web-desktop/src/api mall-web-desktop/src/utils
git commit -m "feat: add router, Vuex store, and API request layer"
```

---

### Task 3: 布局壳 Layout + 公共组件

**Files:**
- Create: `src/views/layout/Index.vue`
- Create: `src/components/SearchBar.vue`
- Create: `src/components/CartIcon.vue`
- Create: `src/components/UserDropdown.vue`
- Create: `src/components/CategorySidebar.vue`

- [ ] **Step 1: 创建 SearchBar 组件**

`src/components/SearchBar.vue`:
```vue
<template>
  <div class="search-bar">
    <el-input
      v-model="keyword"
      placeholder="搜索商品"
      prefix-icon="el-icon-search"
      @keyup.enter.native="search"
      clearable
    />
  </div>
</template>

<script>
export default {
  name: 'SearchBar',
  data() {
    return { keyword: '' }
  },
  methods: {
    search() {
      if (this.keyword.trim()) {
        this.$router.push({ name: 'Category', query: { keyword: this.keyword } })
      }
    }
  }
}
</script>

<style scoped>
.search-bar { width: 400px; margin: 0 40px; }
</style>
```

- [ ] **Step 2: 创建 CartIcon 组件**

`src/components/CartIcon.vue`:
```vue
<template>
  <el-badge :value="totalCount" :hidden="totalCount === 0" class="cart-badge">
    <i class="el-icon-shopping-cart-2" style="font-size:24px;cursor:pointer" @click="$router.push('/cart')"></i>
    <span style="margin-left:4px;cursor:pointer" @click="$router.push('/cart')">购物车</span>
  </el-badge>
</template>

<script>
import { mapState } from 'vuex'
export default {
  name: 'CartIcon',
  computed: { ...mapState('cart', ['totalCount']) },
  mounted() { this.$store.dispatch('cart/fetchCart') }
}
</script>

<style scoped>
.cart-badge { margin-right: 30px; }
.cart-badge >>> .el-badge__content { background-color: #F56C6C; }
</style>
```

- [ ] **Step 3: 创建 UserDropdown 组件**

`src/components/UserDropdown.vue`:
```vue
<template>
  <div class="user-area">
    <template v-if="isLoggedIn">
      <el-dropdown @command="handleCommand">
        <span class="user-dropdown">
          <i class="el-icon-user-solid"></i> {{ userInfo.username || '用户' }} <i class="el-icon-arrow-down"></i>
        </span>
        <el-dropdown-menu slot="dropdown">
          <el-dropdown-item command="profile">个人中心</el-dropdown-item>
          <el-dropdown-item command="orders">我的订单</el-dropdown-item>
          <el-dropdown-item command="address">收货地址</el-dropdown-item>
          <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
    </template>
    <template v-else>
      <el-button type="text" @click="$router.push('/login')">登录</el-button>
      <el-button type="primary" size="small" @click="$router.push('/register')">注册</el-button>
    </template>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex'
export default {
  name: 'UserDropdown',
  computed: {
    ...mapState('user', ['userInfo']),
    isLoggedIn() { return !!this.$store.state.user.token }
  },
  mounted() {
    if (this.isLoggedIn) { this.$store.dispatch('user/getUserInfo') }
  },
  methods: {
    ...mapActions('user', ['logout']),
    handleCommand(cmd) {
      if (cmd === 'logout') { this.logout(); this.$router.push('/') }
      else if (cmd === 'profile') this.$router.push('/user')
      else if (cmd === 'orders') this.$router.push('/order')
      else if (cmd === 'address') this.$router.push('/user/address')
    }
  }
}
</script>

<style scoped>
.user-area { display: flex; align-items: center; }
.user-dropdown { cursor: pointer; color: #303133; }
</style>
```

- [ ] **Step 4: 创建 CategorySidebar 组件**

`src/components/CategorySidebar.vue`:
```vue
<template>
  <div class="category-sidebar">
    <h3 class="sidebar-title">全部商品分类</h3>
    <el-menu :default-active="activeIndex" @select="handleSelect">
      <el-submenu v-for="cat in categories" :key="cat.id" :index="String(cat.id)">
        <template slot="title">
          <i :class="cat.icon || 'el-icon-goods'"></i>
          <span>{{ cat.name }}</span>
        </template>
        <el-menu-item
          v-for="child in cat.children"
          :key="child.id"
          :index="String(child.id)"
        >{{ child.name }}</el-menu-item>
      </el-submenu>
    </el-menu>
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  name: 'CategorySidebar',
  data() {
    return {
      categories: [],
      activeIndex: ''
    }
  },
  mounted() {
    this.fetchCategories()
  },
  methods: {
    async fetchCategories() {
      try {
        const res = await request.get('/product/category/list')
        this.categories = res.data || []
      } catch (e) {
        console.warn('加载分类失败', e)
      }
    },
    handleSelect(index) {
      this.activeIndex = index
      this.$router.push({ name: 'Category', params: { id: index } })
    }
  }
}
</script>

<style scoped>
.category-sidebar {
  width: 220px;
  background: #fff;
  border-right: 1px solid #EBEEF5;
  min-height: 400px;
}
.sidebar-title {
  padding: 16px;
  font-size: 15px;
  font-weight: 600;
  background: #F5F7FA;
  border-bottom: 1px solid #EBEEF5;
}
</style>
```

- [ ] **Step 5: 创建 Layout 壳**

`src/views/layout/Index.vue`:
```vue
<template>
  <div class="layout">
    <!-- 顶部导航 -->
    <header class="layout-header">
      <div class="header-inner">
        <router-link to="/" class="logo">MALL商城</router-link>
        <SearchBar />
        <div class="header-right">
          <CartIcon />
          <UserDropdown />
        </div>
      </div>
    </header>

    <!-- 主体区域 -->
    <div class="layout-body">
      <!-- 只在首页和分类页显示侧栏 -->
      <CategorySidebar v-if="showSidebar" />
      <main :class="['layout-main', { 'has-sidebar': showSidebar }]">
        <router-view />
      </main>
    </div>

    <!-- 底部 -->
    <footer class="layout-footer">
      <div class="footer-inner">
        <div class="footer-col">
          <h4>购物指南</h4>
          <p>购物流程</p><p>会员介绍</p><p>常见问题</p>
        </div>
        <div class="footer-col">
          <h4>配送方式</h4>
          <p>上门自提</p><p>快递运输</p><p>配送时效</p>
        </div>
        <div class="footer-col">
          <h4>售后服务</h4>
          <p>退换货政策</p><p>退款说明</p><p>联系客服</p>
        </div>
        <div class="footer-col">
          <h4>关于我们</h4>
          <p>公司介绍</p><p>联系我们</p><p>加入我们</p>
        </div>
      </div>
      <div class="footer-copyright">© 2026 MALL商城 版权所有</div>
    </footer>

    <!-- 客服悬浮按钮 -->
    <ChatWidget />
  </div>
</template>

<script>
import SearchBar from '@/components/SearchBar.vue'
import CartIcon from '@/components/CartIcon.vue'
import UserDropdown from '@/components/UserDropdown.vue'
import CategorySidebar from '@/components/CategorySidebar.vue'
import ChatWidget from '@/components/ChatWidget.vue'

export default {
  name: 'Layout',
  components: { SearchBar, CartIcon, UserDropdown, CategorySidebar, ChatWidget },
  computed: {
    showSidebar() {
      return ['Home', 'Category'].includes(this.$route.name)
    }
  }
}
</script>

<style scoped>
.layout { min-height: 100vh; display: flex; flex-direction: column; }
.layout-header {
  position: fixed; top: 0; left: 0; right: 0; z-index: 1000;
  height: 60px; background: #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.08);
}
.header-inner {
  max-width: 1200px; margin: 0 auto; display: flex; align-items: center;
  height: 100%; padding: 0 20px;
}
.logo { font-size: 22px; font-weight: 700; color: #409EFF; white-space: nowrap; }
.header-right { display: flex; align-items: center; margin-left: auto; }
.layout-body { display: flex; margin-top: 60px; flex: 1; }
.layout-main { flex: 1; padding: 0; }
.layout-main.has-sidebar { max-width: 980px; padding: 20px; }
.layout-footer { background: #2C3E50; color: #BDC3C7; padding: 40px 0 20px; margin-top: auto; }
.footer-inner { max-width: 1200px; margin: 0 auto; display: flex; justify-content: space-between; padding: 0 20px; }
.footer-col h4 { color: #fff; margin-bottom: 12px; font-size: 15px; }
.footer-col p { font-size: 13px; margin-bottom: 6px; cursor: pointer; }
.footer-col p:hover { color: #409EFF; }
.footer-copyright { text-align: center; margin-top: 24px; font-size: 12px; color: #7F8C8D; }
</style>
```

- [ ] **Step 6: 创建 ChatWidget 占位（后续完善）**

`src/components/ChatWidget.vue`:
```vue
<template>
  <div class="chat-widget">
    <el-badge :value="unread" :hidden="unread === 0">
      <el-button type="primary" icon="el-icon-service" circle @click="visible = true" class="chat-btn"></el-button>
    </el-badge>
    <el-drawer title="在线客服" :visible.sync="visible" size="380px" direction="rtl">
      <div class="chat-body">客服功能开发中...</div>
    </el-drawer>
  </div>
</template>

<script>
import { mapState } from 'vuex'
export default {
  name: 'ChatWidget',
  data() { return { visible: false } },
  computed: { ...mapState('chat', ['unreadCount']), unread() { return this.unreadCount } }
}
</script>

<style scoped>
.chat-widget { position: fixed; right: 24px; bottom: 80px; z-index: 999; }
.chat-btn { width: 50px; height: 50px; font-size: 24px; box-shadow: 0 4px 12px rgba(64,158,255,0.4); }
.chat-body { padding: 20px; }
</style>
```

- [ ] **Step 7: 提交**

```bash
git add mall-web-desktop/src/views/layout mall-web-desktop/src/components
git commit -m "feat: add layout shell, sidebar, search bar, cart icon, user dropdown"
```

---

### Task 4: 首页

**Files:**
- Create: `src/views/home/Index.vue`
- Create: `src/components/ProductCard.vue`
- Create: `src/api/home.js`

- [ ] **Step 1: 创建 src/api/home.js**

```javascript
import request from './request'

export function getHomeData() {
  return request.get('/home/content')
}
```

- [ ] **Step 2: 创建 ProductCard 组件**

`src/components/ProductCard.vue`:
```vue
<template>
  <div class="product-card" @click="$router.push(`/product/${product.id}`)">
    <el-image :src="product.pic || product.albumPics" fit="cover" class="product-img">
      <div slot="error" class="image-slot"><i class="el-icon-picture-outline"></i></div>
    </el-image>
    <div class="product-info">
      <h4 class="product-name">{{ product.name }}</h4>
      <p class="product-desc">{{ product.subTitle || product.description }}</p>
      <div class="product-bottom">
        <span class="product-price">¥{{ product.price }}</span>
        <span class="product-sales" v-if="product.sale">已售{{ product.sale }}</span>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ProductCard',
  props: { product: { type: Object, required: true } }
}
</script>

<style scoped>
.product-card {
  background: #fff; border-radius: 4px; overflow: hidden; cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}
.product-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.1); }
.product-img { width: 100%; height: 200px; }
.product-info { padding: 12px; }
.product-name { font-size: 14px; font-weight: 500; margin-bottom: 4px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.product-desc { font-size: 12px; color: #909399; margin-bottom: 8px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.product-bottom { display: flex; justify-content: space-between; align-items: center; }
.product-price { color: #F56C6C; font-size: 16px; font-weight: 600; }
.product-sales { font-size: 12px; color: #909399; }
.image-slot { display: flex; align-items: center; justify-content: center; height: 100%; background: #F5F7FA; color: #C0C4CC; font-size: 28px; }
</style>
```

- [ ] **Step 3: 创建首页**

`src/views/home/Index.vue`:
```vue
<template>
  <div class="home">
    <!-- 轮播广告 -->
    <el-carousel height="400px" class="home-carousel">
      <el-carousel-item v-for="ad in advertiseList" :key="ad.id">
        <el-image :src="ad.pic" fit="cover" style="width:100%;height:100%" @click="navToAd(ad)" />
      </el-carousel-item>
    </el-carousel>

    <!-- 限时特惠 -->
    <section class="home-section" v-if="hotProducts.length">
      <h2 class="section-title">限时特惠</h2>
      <el-row :gutter="20">
        <el-col :span="6" v-for="p in hotProducts" :key="p.id">
          <ProductCard :product="p" />
        </el-col>
      </el-row>
    </section>

    <!-- 品牌制造商 -->
    <section class="home-section" v-if="brandList.length">
      <h2 class="section-title">品牌制造商</h2>
      <el-row :gutter="20">
        <el-col :span="6" v-for="b in brandList" :key="b.id">
          <div class="brand-card" @click="navToBrand(b)">
            <el-image :src="b.logo" fit="contain" style="height:80px" />
            <p>{{ b.name }}</p>
          </div>
        </el-col>
      </el-row>
    </section>

    <!-- 猜你喜欢 -->
    <section class="home-section" v-if="guessList.length">
      <h2 class="section-title">猜你喜欢</h2>
      <el-row :gutter="20">
        <el-col :span="6" v-for="p in guessList" :key="p.id">
          <ProductCard :product="p" />
        </el-col>
      </el-row>
    </section>

    <!-- 热销排行 -->
    <section class="home-section" v-if="rankList.length">
      <h2 class="section-title">热销排行</h2>
      <div class="rank-list">
        <div v-for="(item, idx) in rankList" :key="item.id" class="rank-item" @click="$router.push(`/product/${item.id}`)">
          <span class="rank-num" :class="{ top3: idx < 3 }">{{ idx + 1 }}</span>
          <span class="rank-name">{{ item.name }}</span>
          <span class="rank-price">¥{{ item.price }}</span>
        </div>
      </div>
    </section>
  </div>
</template>

<script>
import ProductCard from '@/components/ProductCard.vue'
import { getHomeData } from '@/api/home'

export default {
  name: 'Home',
  components: { ProductCard },
  data() {
    return {
      advertiseList: [],
      hotProducts: [],
      brandList: [],
      guessList: [],
      rankList: []
    }
  },
  mounted() { this.fetchData() },
  methods: {
    async fetchData() {
      try {
        const res = await getHomeData()
        if (res.data) {
          this.advertiseList = res.data.advertiseList || []
          this.hotProducts = res.data.hotProductList || []
          this.brandList = res.data.brandList || []
          this.guessList = res.data.newProductList || []
          this.rankList = res.data.subjectList || []
        }
      } catch (e) {
        console.warn('加载首页数据失败', e)
      }
    },
    navToAd(ad) { if (ad.url) this.$router.push(ad.url) },
    navToBrand(b) { this.$router.push({ name: 'Category', query: { brandId: b.id } }) }
  }
}
</script>

<style scoped>
.home { padding-bottom: 40px; }
.home-carousel { margin-bottom: 30px; }
.home-section { padding: 0 20px; margin-bottom: 40px; }
.section-title { font-size: 20px; font-weight: 600; margin-bottom: 16px; padding-left: 10px; border-left: 4px solid #409EFF; }
.brand-card { background: #fff; padding: 20px; text-align: center; cursor: pointer; border-radius: 4px; transition: box-shadow 0.2s; }
.brand-card:hover { box-shadow: 0 2px 12px rgba(0,0,0,0.1); }
.brand-card p { margin-top: 10px; font-size: 14px; font-weight: 500; }
.rank-list { background: #fff; border-radius: 4px; padding: 10px 16px; }
.rank-item { display: flex; align-items: center; padding: 10px 0; border-bottom: 1px solid #F2F6FC; cursor: pointer; }
.rank-item:last-child { border-bottom: none; }
.rank-item:hover { color: #409EFF; }
.rank-num { width: 24px; height: 24px; line-height: 24px; text-align: center; border-radius: 4px; background: #909399; color: #fff; font-size: 12px; margin-right: 12px; }
.rank-num.top3 { background: #F56C6C; }
.rank-name { flex: 1; font-size: 14px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.rank-price { color: #F56C6C; font-weight: 500; }
</style>
```

- [ ] **Step 4: 提交**

```bash
git add mall-web-desktop/src/views/home mall-web-desktop/src/api/home.js mall-web-desktop/src/components/ProductCard.vue
git commit -m "feat: add home page with carousel, hot products, brands, recommendations"
```

---

### Task 5: 商品分类/列表页 + 详情页

**Files:**
- Create: `src/views/category/Index.vue`
- Create: `src/views/product/Index.vue`
- Create: `src/api/product.js`

- [ ] **Step 1: 创建 src/api/product.js**

```javascript
import request from './request'

export function getProductList(params) {
  return request.get('/product/list', { params })
}

export function getProductDetail(id) {
  return request.get(`/product/detail/${id}`)
}

export function getCategoryList() {
  return request.get('/product/category/list')
}
```

- [ ] **Step 2: 创建分类/列表页**

`src/views/category/Index.vue`:
```vue
<template>
  <div class="category-page">
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item v-if="categoryName">{{ categoryName }}</el-breadcrumb-item>
    </el-breadcrumb>

    <!-- 排序栏 -->
    <div class="sort-bar">
      <el-radio-group v-model="sortType" size="small" @change="handleSort">
        <el-radio-button label="0">综合</el-radio-button>
        <el-radio-button label="1">销量</el-radio-button>
        <el-radio-button label="2">价格</el-radio-button>
        <el-radio-button label="3">最新</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 商品网格 -->
    <el-row :gutter="16">
      <el-col :span="6" v-for="p in productList" :key="p.id" style="margin-bottom:16px">
        <ProductCard :product="p" />
      </el-col>
    </el-row>

    <!-- 空状态 -->
    <el-empty v-if="!loading && productList.length === 0" description="暂无商品" />

    <!-- 分页 -->
    <div class="pagination-wrap" v-if="total > 0">
      <el-pagination
        background layout="prev, pager, next" :total="total"
        :page-size="pageSize" :current-page.sync="pageNum"
        @current-change="fetchList"
      />
    </div>
  </div>
</template>

<script>
import ProductCard from '@/components/ProductCard.vue'
import { getProductList } from '@/api/product'

export default {
  name: 'CategoryPage',
  components: { ProductCard },
  data() {
    return {
      productList: [],
      total: 0,
      pageNum: 1,
      pageSize: 20,
      sortType: '0',
      categoryName: '',
      loading: false
    }
  },
  watch: {
    '$route': 'fetchList'
  },
  mounted() { this.fetchList() },
  methods: {
    async fetchList() {
      this.loading = true
      try {
        const params = {
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          sort: this.sortType
        }
        if (this.$route.params.id) params.categoryId = this.$route.params.id
        if (this.$route.query.keyword) params.keyword = this.$route.query.keyword
        if (this.$route.query.brandId) params.brandId = this.$route.query.brandId

        const res = await getProductList(params)
        this.productList = res.data?.list || []
        this.total = res.data?.total || 0
      } catch (e) {
        console.warn('加载商品列表失败', e)
      }
      this.loading = false
    },
    handleSort() { this.pageNum = 1; this.fetchList() }
  }
}
</script>

<style scoped>
.category-page { max-width: 1200px; margin: 0 auto; padding: 20px; }
.sort-bar { margin: 16px 0 20px; }
.pagination-wrap { text-align: center; margin-top: 30px; }
</style>
```

- [ ] **Step 3: 创建商品详情页**

`src/views/product/Index.vue`:
```vue
<template>
  <div class="product-detail" v-loading="loading">
    <el-breadcrumb separator="/" style="margin-bottom:20px">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item :to="{ path: '/category' }">{{ product.categoryName }}</el-breadcrumb-item>
      <el-breadcrumb-item>{{ product.name }}</el-breadcrumb-item>
    </el-breadcrumb>

    <div class="detail-top">
      <!-- 图片 -->
      <div class="detail-gallery">
        <el-image :src="currentPic" fit="cover" style="width:100%;height:400px" />
        <div class="thumb-list">
          <img
            v-for="(pic, idx) in pics" :key="idx" :src="pic"
            :class="{ active: pic === currentPic }"
            @click="currentPic = pic"
          />
        </div>
      </div>

      <!-- 商品信息 -->
      <div class="detail-info">
        <h1 class="product-title">{{ product.name }}</h1>
        <p class="product-subtitle">{{ product.subTitle }}</p>
        <div class="product-price-box">
          <span class="price-label">价格</span>
          <span class="price-value">¥{{ product.price }}</span>
        </div>
        <div class="product-meta">
          <span>库存：{{ product.stock || '--' }}件</span>
          <span>销量：{{ product.sale || 0 }}</span>
        </div>
        <div class="product-actions">
          <el-input-number v-model="quantity" :min="1" :max="99" size="small" style="width:120px" />
          <el-button type="danger" plain @click="addToCart">加入购物车</el-button>
          <el-button type="danger" @click="buyNow">立即购买</el-button>
        </div>
      </div>
    </div>

    <!-- 详情 Tab -->
    <el-tabs v-model="activeTab" class="detail-tabs">
      <el-tab-pane label="图文详情" name="desc">
        <div v-html="product.detailHtml || product.description" class="detail-html"></div>
      </el-tab-pane>
      <el-tab-pane label="规格参数" name="specs">
        <el-table :data="specs" style="width:100%">
          <el-table-column prop="name" label="参数名" width="200" />
          <el-table-column prop="value" label="参数值" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="用户评论" name="comments">
        <div v-for="c in comments" :key="c.id" class="comment-item">
          <div class="comment-header">
            <span class="comment-user">{{ c.memberName }}</span>
            <el-rate :value="c.star" disabled show-score text-color="#ff9900" />
          </div>
          <p class="comment-content">{{ c.content }}</p>
          <p class="comment-time">{{ c.createTime }}</p>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import { getProductDetail } from '@/api/product'
import { mapActions } from 'vuex'

export default {
  name: 'ProductDetail',
  data() {
    return {
      product: {},
      pics: [],
      currentPic: '',
      quantity: 1,
      activeTab: 'desc',
      comments: [],
      loading: false
    }
  },
  computed: {
    specs() {
      return this.product.attributeList || []
    }
  },
  mounted() { this.fetchDetail() },
  methods: {
    ...mapActions('cart', ['addItem']),
    async fetchDetail() {
      this.loading = true
      try {
        const id = this.$route.params.id
        const res = await getProductDetail(id)
        this.product = res.data || {}
        this.pics = this.product.albumPics ? this.product.albumPics.split(',') : []
        this.currentPic = this.pics[0] || this.product.pic
        this.comments = res.data.commentList || []
      } catch (e) { console.warn('加载商品详情失败', e) }
      this.loading = false
    },
    addToCart() {
      this.addItem({ productId: this.product.id, skuId: null, quantity: this.quantity })
      this.$message.success('已加入购物车')
    },
    buyNow() {
      this.addItem({ productId: this.product.id, skuId: null, quantity: this.quantity })
      this.$router.push('/cart')
    }
  }
}
</script>

<style scoped>
.product-detail { max-width: 1200px; margin: 0 auto; padding: 20px; }
.detail-top { display: flex; gap: 40px; margin-bottom: 40px; background: #fff; padding: 24px; border-radius: 4px; }
.detail-gallery { width: 50%; }
.thumb-list { display: flex; gap: 8px; margin-top: 12px; }
.thumb-list img { width: 60px; height: 60px; object-fit: cover; cursor: pointer; border: 2px solid transparent; border-radius: 4px; }
.thumb-list img.active { border-color: #409EFF; }
.detail-info { flex: 1; }
.product-title { font-size: 20px; font-weight: 600; margin-bottom: 8px; }
.product-subtitle { color: #909399; font-size: 14px; margin-bottom: 16px; }
.product-price-box { background: #FEF0F0; padding: 16px; margin-bottom: 16px; border-radius: 4px; }
.price-label { font-size: 14px; color: #909399; margin-right: 12px; }
.price-value { font-size: 28px; color: #F56C6C; font-weight: 700; }
.product-meta { display: flex; gap: 20px; margin-bottom: 20px; color: #606266; font-size: 13px; }
.product-actions { display: flex; gap: 12px; align-items: center; }
.detail-tabs { margin-top: 30px; background: #fff; padding: 20px; border-radius: 4px; }
.detail-html { max-width: 800px; margin: 0 auto; }
.comment-item { padding: 16px 0; border-bottom: 1px solid #EBEEF5; }
.comment-header { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; }
.comment-user { font-weight: 500; }
.comment-content { font-size: 14px; color: #303133; margin-bottom: 4px; }
.comment-time { font-size: 12px; color: #C0C4CC; }
</style>
```

- [ ] **Step 4: 提交**

```bash
git add mall-web-desktop/src/views/category mall-web-desktop/src/views/product mall-web-desktop/src/api/product.js
git commit -m "feat: add category list page and product detail page"
```

---

### Task 6: 购物车 + 用户模块

**Files:**
- Create: `src/views/cart/Index.vue`
- Create: `src/views/user/Login.vue`
- Create: `src/views/user/Register.vue`
- Create: `src/views/user/Profile.vue`
- Create: `src/views/user/Address.vue`

- [ ] **Step 1: 创建购物车页**

`src/views/cart/Index.vue`:
```vue
<template>
  <div class="cart-page" v-loading="loading">
    <h2>我的购物车</h2>
    <el-table :data="items" ref="cartTable" @selection-change="handleSelection" v-if="items.length">
      <el-table-column type="selection" width="55" />
      <el-table-column label="商品" width="400">
        <template slot-scope="{row}">
          <div class="cart-product">
            <el-image :src="row.pic" fit="cover" style="width:80px;height:80px" />
            <span class="cart-product-name">{{ row.name || row.productName }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="单价" width="120">
        <template slot-scope="{row}">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column label="数量" width="150">
        <template slot-scope="{row}">
          <el-input-number v-model="row.quantity" :min="1" :max="99" size="small" @change="updateQty(row)" />
        </template>
      </el-table-column>
      <el-table-column label="小计" width="120">
        <template slot-scope="{row}">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template slot-scope="{row}">
          <el-button type="text" @click="removeOne(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-else description="购物车空空如也" />

    <div class="cart-footer" v-if="items.length">
      <el-checkbox v-model="selectAll" @change="toggleSelectAll">全选</el-checkbox>
      <span class="cart-total">
        已选 <b>{{ selectedItems.length }}</b> 件，合计：<b class="price-red">¥{{ totalPrice.toFixed(2) }}</b>
      </span>
      <el-button type="danger" @click="checkout" :disabled="selectedItems.length === 0">去结算</el-button>
    </div>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex'

export default {
  name: 'CartPage',
  data() {
    return { selectedItems: [], selectAll: false, loading: false }
  },
  computed: {
    ...mapState('cart', ['items']),
    totalPrice() {
      return this.selectedItems.reduce((s, i) => s + i.price * i.quantity, 0)
    }
  },
  mounted() { this.fetchCartData() },
  methods: {
    ...mapActions('cart', ['fetchCart', 'removeItem', 'updateQuantity']),
    async fetchCartData() {
      this.loading = true
      await this.fetchCart()
      this.loading = false
    },
    handleSelection(val) { this.selectedItems = val },
    toggleSelectAll(val) {
      if (val) this.$refs.cartTable.toggleAllSelection()
      else this.$refs.cartTable.clearSelection()
    },
    async updateQty(row) {
      await this.updateQuantity({ cartItemId: row.id, quantity: row.quantity })
    },
    async removeOne(row) {
      await this.removeItem(row.id)
    },
    checkout() {
      this.$router.push('/order')
    }
  }
}
</script>

<style scoped>
.cart-page { max-width: 1200px; margin: 0 auto; padding: 20px; }
.cart-page h2 { margin-bottom: 20px; }
.cart-product { display: flex; align-items: center; gap: 12px; }
.cart-product-name { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 280px; }
.cart-footer { display: flex; align-items: center; justify-content: flex-end; gap: 20px; margin-top: 20px; padding: 16px; background: #fff; border-radius: 4px; }
.cart-total { font-size: 15px; }
.price-red { color: #F56C6C; font-size: 18px; }
</style>
```

- [ ] **Step 2: 创建登录页**

`src/views/user/Login.vue`:
```vue
<template>
  <div class="auth-page">
    <div class="auth-card">
      <h2>登录 MALL商城</h2>
      <el-form :model="form" :rules="rules" ref="loginForm" label-position="top">
        <el-form-item label="用户名/手机号" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" prefix-icon="el-icon-user" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" prefix-icon="el-icon-lock" @keyup.enter.native="login" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="login" :loading="loading" style="width:100%">登录</el-button>
        </el-form-item>
      </el-form>
      <p class="auth-link">还没有账号？<router-link to="/register">立即注册</router-link></p>
    </div>
  </div>
</template>

<script>
import { mapActions } from 'vuex'

export default {
  name: 'Login',
  data() {
    return {
      form: { username: 'test', password: '123456' },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      },
      loading: false
    }
  },
  methods: {
    ...mapActions('user', ['login']),
    async login() {
      try {
        await this.$refs.loginForm.validate()
        this.loading = true
        await this.$store.dispatch('user/login', this.form)
        this.$message.success('登录成功')
        this.$router.push('/')
      } catch (e) {
        if (e.message) this.$message.error(e.message)
      }
      this.loading = false
    }
  }
}
</script>

<style scoped>
.auth-page { display: flex; justify-content: center; align-items: center; min-height: 100vh; background: #F5F7FA; }
.auth-card { width: 400px; background: #fff; padding: 40px; border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,0.08); }
.auth-card h2 { text-align: center; margin-bottom: 30px; color: #303133; }
.auth-link { text-align: center; margin-top: 16px; font-size: 14px; color: #909399; }
.auth-link a { color: #409EFF; }
</style>
```

- [ ] **Step 3: 创建注册页**

`src/views/user/Register.vue`:
```vue
<template>
  <div class="auth-page">
    <div class="auth-card">
      <h2>注册 MALL商城</h2>
      <el-form :model="form" :rules="rules" ref="regForm" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="register" :loading="loading" style="width:100%">注册</el-button>
        </el-form-item>
      </el-form>
      <p class="auth-link">已有账号？<router-link to="/login">立即登录</router-link></p>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Register',
  data() {
    const validateConfirm = (rule, value, callback) => {
      if (value !== this.form.password) callback(new Error('两次输入的密码不一致'))
      else callback()
    }
    return {
      form: { username: '', password: '', confirmPassword: '' },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }],
        confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }]
      },
      loading: false
    }
  },
  methods: {
    async register() {
      try {
        await this.$refs.regForm.validate()
        this.loading = true
        await this.$store.dispatch('user/register', this.form)
        this.$message.success('注册成功，请登录')
        this.$router.push('/login')
      } catch (e) {
        if (e.message) this.$message.error(e.message)
      }
      this.loading = false
    }
  }
}
</script>

<style scoped>
.auth-page { display: flex; justify-content: center; align-items: center; min-height: 100vh; background: #F5F7FA; }
.auth-card { width: 400px; background: #fff; padding: 40px; border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,0.08); }
.auth-card h2 { text-align: center; margin-bottom: 30px; color: #303133; }
.auth-link { text-align: center; margin-top: 16px; font-size: 14px; color: #909399; }
.auth-link a { color: #409EFF; }
</style>
```

- [ ] **Step 4: 创建个人中心页**

`src/views/user/Profile.vue`:
```vue
<template>
  <div class="profile-page">
    <h2>个人中心</h2>
    <el-card>
      <el-descriptions title="基本信息" :column="2" border>
        <el-descriptions-item label="用户名">{{ userInfo.username }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ userInfo.phone || '未绑定' }}</el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ userInfo.createTime }}</el-descriptions-item>
      </el-descriptions>
      <div style="margin-top:30px">
        <el-button type="primary" @click="$router.push('/order')">我的订单</el-button>
        <el-button @click="$router.push('/user/address')">收货地址管理</el-button>
        <el-button type="danger" @click="doLogout">退出登录</el-button>
      </div>
    </el-card>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex'

export default {
  name: 'Profile',
  computed: { ...mapState('user', ['userInfo']) },
  mounted() { this.$store.dispatch('user/getUserInfo') },
  methods: {
    ...mapActions('user', ['logout']),
    doLogout() {
      this.logout()
      this.$router.push('/')
    }
  }
}
</script>

<style scoped>
.profile-page { max-width: 1200px; margin: 0 auto; padding: 20px; }
.profile-page h2 { margin-bottom: 20px; }
</style>
```

- [ ] **Step 5: 创建地址管理页**

`src/views/user/Address.vue`:
```vue
<template>
  <div class="address-page">
    <div class="address-header">
      <h2>收货地址管理</h2>
      <el-button type="primary" @click="openDialog()">新增地址</el-button>
    </div>

    <el-row :gutter="20">
      <el-col :span="8" v-for="addr in addresses" :key="addr.id" style="margin-bottom:20px">
        <el-card shadow="hover">
          <div class="addr-card">
            <div class="addr-contact">
              <b>{{ addr.name }}</b>
              <span style="margin-left:12px;color:#909399">{{ addr.phoneNumber }}</span>
              <el-tag size="mini" v-if="addr.defaultStatus === 1" type="success" style="margin-left:8px">默认</el-tag>
            </div>
            <p class="addr-detail">{{ addr.province }}{{ addr.city }}{{ addr.region }} {{ addr.detailAddress }}</p>
            <div class="addr-actions">
              <el-button type="text" size="small" @click="openDialog(addr)">编辑</el-button>
              <el-button type="text" size="small" style="color:#F56C6C" @click="removeAddr(addr.id)">删除</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 地址弹窗表单 -->
    <el-dialog :title="editing ? '编辑地址' : '新增地址'" :visible.sync="dialogVisible" width="500px">
      <el-form :model="addrForm" label-width="80px">
        <el-form-item label="收货人"><el-input v-model="addrForm.name" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="addrForm.phoneNumber" /></el-form-item>
        <el-form-item label="所在地区">
          <el-cascader v-model="addrForm.region" :options="regionOptions" placeholder="请选择省市区" style="width:100%" />
        </el-form-item>
        <el-form-item label="详细地址"><el-input v-model="addrForm.detailAddress" type="textarea" /></el-form-item>
        <el-form-item label="设为默认"><el-switch v-model="addrForm.defaultStatus" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/api/request'

export default {
  name: 'AddressPage',
  data() {
    return {
      addresses: [],
      dialogVisible: false,
      editing: false,
      addrForm: { name: '', phoneNumber: '', region: [], detailAddress: '', defaultStatus: 0 },
      regionOptions: []
    }
  },
  mounted() { this.fetchAddresses() },
  methods: {
    async fetchAddresses() {
      try {
        const res = await request.get('/member/address/list')
        this.addresses = res.data || []
      } catch (e) { console.warn('加载地址失败', e) }
    },
    openDialog(addr) {
      this.editing = !!addr
      if (addr) {
        this.addrForm = { ...addr, region: [addr.province, addr.city, addr.region] }
      } else {
        this.addrForm = { name: '', phoneNumber: '', region: [], detailAddress: '', defaultStatus: 0 }
      }
      this.dialogVisible = true
    },
    async saveAddress() {
      try {
        const [province, city, region] = this.addrForm.region
        const data = { ...this.addrForm, province, city, region }
        if (this.editing) {
          await request.post(`/member/address/update/${this.addrForm.id}`, data)
        } else {
          await request.post('/member/address/add', data)
        }
        this.$message.success('保存成功')
        this.dialogVisible = false
        this.fetchAddresses()
      } catch (e) { this.$message.error('保存失败') }
    },
    async removeAddr(id) {
      try {
        await this.$confirm('确认删除该地址？', '提示', { type: 'warning' })
        await request.post(`/member/address/delete/${id}`)
        this.$message.success('已删除')
        this.fetchAddresses()
      } catch (e) {}
    }
  }
}
</script>

<style scoped>
.address-page { max-width: 1200px; margin: 0 auto; padding: 20px; }
.address-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.addr-card { min-height: 120px; }
.addr-contact { margin-bottom: 8px; }
.addr-detail { color: #606266; font-size: 13px; margin-bottom: 12px; line-height: 1.6; }
.addr-actions { border-top: 1px solid #EBEEF5; padding-top: 8px; }
</style>
```

- [ ] **Step 6: 提交**

```bash
git add mall-web-desktop/src/views/cart mall-web-desktop/src/views/user
git commit -m "feat: add cart page, login, register, profile, and address management"
```

---

### Task 7: 订单 + 支付 + 客服完善

**Files:**
- Create: `src/views/order/List.vue`
- Create: `src/views/order/Detail.vue`
- Create: `src/views/order/ReturnApply.vue`
- Create: `src/views/pay/Index.vue`
- Modify: `src/components/ChatWidget.vue`（完善客服聊天）
- Create: `src/api/order.js`
- Create: `src/api/chat.js`

- [ ] **Step 1: 创建 API 文件**

`src/api/order.js`:
```javascript
import request from './request'

export function getOrderList(params) {
  return request.get('/order/list', { params })
}

export function getOrderDetail(id) {
  return request.get(`/order/detail/${id}`)
}

export function submitReturn(data) {
  return request.post('/return/apply', data)
}
```

`src/api/chat.js`:
```javascript
import request from './request'

export function sendMessage(sessionId, content) {
  return request.post('/chat/send', { sessionId, content })
}

export function createSession(data) {
  return request.post('/chat/session/create', data)
}

export function getMessages(sessionId) {
  return request.get(`/chat/messages/${sessionId}`)
}
```

- [ ] **Step 2: 创建订单列表页**

`src/views/order/List.vue`:
```vue
<template>
  <div class="order-page">
    <h2>我的订单</h2>
    <el-tabs v-model="activeStatus" @tab-click="fetchOrders">
      <el-tab-pane label="全部" name="" />
      <el-tab-pane label="待付款" name="0" />
      <el-tab-pane label="待发货" name="1" />
      <el-tab-pane label="已发货" name="2" />
      <el-tab-pane label="已完成" name="3" />
    </el-tabs>

    <el-card v-for="order in orders" :key="order.id" class="order-card">
      <div class="order-header">
        <span>订单号：{{ order.orderSn || order.id }}</span>
        <el-tag :type="statusType(order.status)">{{ statusText(order.status) }}</el-tag>
      </div>
      <div v-for="item in (order.orderItemList || [])" :key="item.id" class="order-item">
        <el-image :src="item.productPic" fit="cover" style="width:60px;height:60px" />
        <span class="order-item-name">{{ item.productName }}</span>
        <span class="order-item-price">¥{{ item.productPrice }} x{{ item.productQuantity }}</span>
      </div>
      <div class="order-footer">
        <span>合计：<b class="price-red">¥{{ order.totalAmount || order.payAmount }}</b></span>
        <div>
          <el-button size="small" @click="$router.push(`/order/${order.id}`)">查看详情</el-button>
          <el-button v-if="order.status === 0" type="primary" size="small" @click="$router.push(`/pay/${order.id}`)">去付款</el-button>
          <el-button v-if="order.status >= 2" type="warning" size="small" @click="$router.push(`/order/return/${order.id}`)">申请退货</el-button>
        </div>
      </div>
    </el-card>

    <el-empty v-if="!loading && orders.length === 0" description="暂无订单" />

    <div class="pagination-wrap" v-if="total > 0">
      <el-pagination background layout="prev, pager, next" :total="total" :page-size="10" :current-page.sync="pageNum" @current-change="fetchOrders" />
    </div>
  </div>
</template>

<script>
import { getOrderList } from '@/api/order'

const STATUS_MAP = { 0: '待付款', 1: '待发货', 2: '已发货', 3: '已完成', 4: '已关闭', 5: '无效' }
const TYPE_MAP = { 0: 'warning', 1: '', 2: 'success', 3: 'info', 4: 'info', 5: 'danger' }

export default {
  name: 'OrderList',
  data() {
    return {
      orders: [], total: 0, pageNum: 1, activeStatus: '', loading: false
    }
  },
  mounted() { this.fetchOrders() },
  methods: {
    async fetchOrders() {
      this.loading = true
      try {
        const params = { pageNum: this.pageNum, pageSize: 10 }
        if (this.activeStatus !== '') params.status = this.activeStatus
        const res = await getOrderList(params)
        this.orders = res.data?.list || []
        this.total = res.data?.total || 0
      } catch (e) { console.warn('加载订单失败', e) }
      this.loading = false
    },
    statusText(s) { return STATUS_MAP[s] || '未知' },
    statusType(s) { return TYPE_MAP[s] || 'info' }
  }
}
</script>

<style scoped>
.order-page { max-width: 1200px; margin: 0 auto; padding: 20px; }
.order-card { margin-bottom: 16px; }
.order-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; padding-bottom: 8px; border-bottom: 1px solid #EBEEF5; }
.order-item { display: flex; align-items: center; gap: 16px; padding: 8px 0; }
.order-item-name { flex: 1; }
.order-item-price { color: #909399; font-size: 13px; }
.order-footer { display: flex; justify-content: space-between; align-items: center; margin-top: 12px; padding-top: 8px; border-top: 1px solid #EBEEF5; }
.price-red { color: #F56C6C; font-size: 16px; }
.pagination-wrap { text-align: center; margin-top: 20px; }
</style>
```

- [ ] **Step 3: 创建订单详情页**

`src/views/order/Detail.vue`:
```vue
<template>
  <div class="order-detail" v-loading="loading">
    <h2>订单详情</h2>
    <el-card v-if="order.id">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ order.orderSn || order.id }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusText(order.status) }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ order.receiverName }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ order.receiverPhone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ order.receiverProvince }}{{ order.receiverCity }}{{ order.receiverRegion }} {{ order.receiverDetailAddress }}</el-descriptions-item>
        <el-descriptions-item label="支付金额">¥{{ order.payAmount || order.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ order.createTime }}</el-descriptions-item>
      </el-descriptions>

      <h3 style="margin-top:24px">商品清单</h3>
      <el-table :data="order.orderItemList || []" style="margin-top:12px">
        <el-table-column label="商品" width="400">
          <template slot-scope="{row}">
            <div style="display:flex;align-items:center;gap:12px">
              <el-image :src="row.productPic" fit="cover" style="width:60px;height:60px" />
              <span>{{ row.productName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" prop="productPrice" />
        <el-table-column label="数量" prop="productQuantity" />
        <el-table-column label="小计">
          <template slot-scope="{row}">¥{{ (row.productPrice * row.productQuantity).toFixed(2) }}</template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { getOrderDetail } from '@/api/order'

export default {
  name: 'OrderDetail',
  data() {
    return { order: {}, loading: false }
  },
  mounted() { this.fetchDetail() },
  methods: {
    async fetchDetail() {
      this.loading = true
      try {
        const id = this.$route.params.id
        const res = await getOrderDetail(id)
        this.order = res.data || {}
      } catch (e) { console.warn('加载订单详情失败', e) }
      this.loading = false
    },
    statusText(s) { return ({ 0: '待付款', 1: '待发货', 2: '已发货', 3: '已完成', 4: '已关闭' })[s] || '未知' }
  }
}
</script>

<style scoped>
.order-detail { max-width: 1200px; margin: 0 auto; padding: 20px; }
h2, h3 { margin-bottom: 16px; }
</style>
```

- [ ] **Step 4: 创建退货申请页**

`src/views/order/ReturnApply.vue`:
```vue
<template>
  <div class="return-page">
    <h2>申请退货</h2>
    <el-card>
      <el-form :model="form" label-width="100px" ref="returnForm">
        <el-form-item label="退货原因" required>
          <el-select v-model="form.reason" placeholder="请选择退货原因" style="width:100%">
            <el-option label="不想要了" value="不想要了" />
            <el-option label="质量问题" value="质量问题" />
            <el-option label="与描述不符" value="与描述不符" />
            <el-option label="物流损坏" value="物流损坏" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="问题描述" required>
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请详细描述问题" />
        </el-form-item>
        <el-form-item label="上传凭证">
          <el-upload action="#" list-type="picture-card" :auto-upload="false">
            <i class="el-icon-plus" />
          </el-upload>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submit" :loading="submitting">提交申请</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { submitReturn } from '@/api/order'

export default {
  name: 'ReturnApply',
  data() {
    return {
      form: { reason: '', description: '' },
      submitting: false
    }
  },
  methods: {
    async submit() {
      if (!this.form.reason || !this.form.description) {
        this.$message.warning('请填写退货原因和描述')
        return
      }
      this.submitting = true
      try {
        await submitReturn({ orderId: this.$route.params.id, ...this.form })
        this.$message.success('退货申请已提交')
        this.$router.push('/order')
      } catch (e) { this.$message.error('提交失败') }
      this.submitting = false
    }
  }
}
</script>

<style scoped>
.return-page { max-width: 800px; margin: 0 auto; padding: 20px; }
h2 { margin-bottom: 20px; }
</style>
```

- [ ] **Step 5: 创建支付页**

`src/views/pay/Index.vue`:
```vue
<template>
  <div class="pay-page">
    <h2>订单确认</h2>
    <el-card v-if="order.id">
      <div class="pay-info">
        <div v-for="item in (order.orderItemList || [])" :key="item.id" class="pay-item">
          <el-image :src="item.productPic" fit="cover" style="width:80px;height:80px" />
          <span class="pay-item-name">{{ item.productName }}</span>
          <span>x{{ item.productQuantity }}</span>
          <span class="pay-item-price">¥{{ (item.productPrice * item.productQuantity).toFixed(2) }}</span>
        </div>
      </div>
      <div class="pay-total">应付金额：<b class="price-red">¥{{ order.payAmount || order.totalAmount }}</b></div>

      <div class="pay-method">
        <h3>选择支付方式</h3>
        <el-radio-group v-model="payMethod">
          <el-radio label="alipay">支付宝</el-radio>
        </el-radio-group>
      </div>

      <el-button type="primary" size="large" @click="doPay" :loading="paying" style="width:200px;margin-top:24px">
        确认支付
      </el-button>
    </el-card>
  </div>
</template>

<script>
import { getOrderDetail } from '@/api/order'
import request from '@/api/request'

export default {
  name: 'PayPage',
  data() {
    return { order: {}, payMethod: 'alipay', paying: false }
  },
  mounted() { this.fetchOrder() },
  methods: {
    async fetchOrder() {
      try {
        const id = this.$route.params.orderId
        const res = await getOrderDetail(id)
        this.order = res.data || {}
      } catch (e) { console.warn('加载订单失败', e) }
    },
    async doPay() {
      this.paying = true
      try {
        const res = await request.post('/alipay/pay', { orderId: this.order.id })
        if (res.data?.form) {
          document.write(res.data.form)
        } else {
          this.$message.success('支付成功')
          this.$router.push('/order')
        }
      } catch (e) { this.$message.error('支付失败') }
      this.paying = false
    }
  }
}
</script>

<style scoped>
.pay-page { max-width: 800px; margin: 0 auto; padding: 20px; }
.pay-info { border-bottom: 1px solid #EBEEF5; padding-bottom: 16px; }
.pay-item { display: flex; align-items: center; gap: 16px; padding: 8px 0; }
.pay-item-name { flex: 1; }
.pay-item-price { font-weight: 600; }
.pay-total { text-align: right; padding: 16px 0; font-size: 16px; }
.price-red { color: #F56C6C; font-size: 24px; }
.pay-method { margin-top: 20px; }
</style>
```

- [ ] **Step 6: 完善客服 ChatWidget**

`src/components/ChatWidget.vue`（替换之前占位）:
```vue
<template>
  <div class="chat-widget">
    <el-badge :value="messages.filter(m => m.senderType === 2 && m.isRead === 0).length" :hidden="!visible" class="chat-badge">
      <el-button type="primary" icon="el-icon-service" circle @click="toggleChat" class="chat-btn"></el-button>
    </el-badge>

    <el-drawer title="在线客服" :visible.sync="visible" size="380px" direction="rtl" @close="onClose">
      <div class="chat-container">
        <div class="chat-messages" ref="msgBox">
          <div v-for="msg in messages" :key="msg.id" :class="['chat-msg', msg.senderType === 1 ? 'msg-self' : 'msg-other']">
            <div class="msg-bubble">{{ msg.content }}</div>
          </div>
          <div v-if="waiting" class="chat-msg msg-other">
            <div class="msg-bubble typing">AI客服正在输入...</div>
          </div>
        </div>
        <div class="chat-input">
          <el-input v-model="inputText" placeholder="输入消息..." @keyup.enter.native="send" />
          <el-button type="primary" size="small" @click="send" :loading="waiting">发送</el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import { createSession, sendMessage, getMessages } from '@/api/chat'

export default {
  name: 'ChatWidget',
  data() {
    return {
      visible: false,
      sessionId: null,
      messages: [],
      inputText: '',
      waiting: false
    }
  },
  methods: {
    toggleChat() {
      this.visible = !this.visible
      if (this.visible && !this.sessionId) this.initSession()
    },
    async initSession() {
      try {
        const res = await createSession({ productId: 0 })
        this.sessionId = res.data?.id
        if (this.sessionId) {
          const msgRes = await getMessages(this.sessionId)
          this.messages = msgRes.data || []
        }
      } catch (e) { console.warn('初始化客服会话失败', e) }
    },
    async send() {
      const text = this.inputText.trim()
      if (!text || !this.sessionId) return
      this.messages.push({ id: Date.now(), content: text, senderType: 1 })
      this.inputText = ''
      this.waiting = true
      this.$nextTick(() => { this.scrollToBottom() })
      try {
        const res = await sendMessage(this.sessionId, text)
        if (res.data) {
          this.messages.push(res.data)
        }
        // 拉取 AI 自动回复（延迟等待）
        setTimeout(async () => {
          const msgRes = await getMessages(this.sessionId)
          this.messages = msgRes.data || []
          this.waiting = false
          this.$nextTick(() => { this.scrollToBottom() })
        }, 3000)
      } catch (e) {
        this.waiting = false
      }
    },
    scrollToBottom() {
      const box = this.$refs.msgBox
      if (box) box.scrollTop = box.scrollHeight
    },
    onClose() { this.visible = false }
  }
}
</script>

<style scoped>
.chat-widget { position: fixed; right: 24px; bottom: 80px; z-index: 999; }
.chat-btn { width: 50px; height: 50px; font-size: 24px; box-shadow: 0 4px 12px rgba(64,158,255,0.4); }
.chat-container { display: flex; flex-direction: column; height: calc(100vh - 100px); }
.chat-messages { flex: 1; overflow-y: auto; padding: 12px; }
.chat-msg { margin-bottom: 12px; display: flex; }
.msg-self { justify-content: flex-end; }
.msg-other { justify-content: flex-start; }
.msg-bubble { max-width: 80%; padding: 10px 14px; border-radius: 8px; font-size: 14px; line-height: 1.5; }
.msg-self .msg-bubble { background: #409EFF; color: #fff; }
.msg-other .msg-bubble { background: #F0F2F5; color: #303133; }
.msg-bubble.typing { background: #F0F2F5; color: #909399; font-style: italic; }
.chat-input { display: flex; gap: 8px; padding: 12px; border-top: 1px solid #EBEEF5; }
</style>
```

- [ ] **Step 7: 提交**

```bash
git add mall-web-desktop/src/views/order mall-web-desktop/src/views/pay mall-web-desktop/src/api/order.js mall-web-desktop/src/api/chat.js mall-web-desktop/src/components/ChatWidget.vue
git commit -m "feat: add order list, detail, return, payment, and chat widget"
```

---

### Task 8: 最终验证 + 提交流程

- [ ] **Step 1: 安装依赖并启动项目**

```bash
cd D:/DownLoad/malldemo-python/mall-web-desktop
rm -rf node_modules package-lock.json
npm install --legacy-peer-deps
npm run dev
```

- [ ] **Step 2: 验证所有页面可访问**

```bash
# 检查首页
curl -s -o /dev/null -w "Home: %{http_code}\n" http://localhost:8090/

# 检查登录页
curl -s -o /dev/null -w "Login: %{http_code}\n" http://localhost:8090/login
```

- [ ] **Step 3: 提交最终版本**

```bash
git add -A
git commit -m "feat: complete mall-web-desktop implementation

- Vue 2 + Element UI desktop e-commerce platform
- 12 pages: home, category, product detail, cart, order list/detail, return, login, register, profile, address, payment
- Shared API with mall-portal (8085)
- Customer service chat widget integrated with Agent (9900)
- JWT auth with route guards
- Responsive layout: header + sidebar + content + footer"

Co-Authored-By: Claude Opus 4.8 <noreply@anthropic.com>
```
