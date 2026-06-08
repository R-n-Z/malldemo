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
.layout-main { flex: 1; }
.layout-main.has-sidebar { max-width: 980px; padding: 0; }
.layout-footer { background: #2C3E50; color: #BDC3C7; padding: 40px 0 20px; margin-top: auto; }
.footer-inner { max-width: 1200px; margin: 0 auto; display: flex; justify-content: space-between; padding: 0 20px; }
.footer-col h4 { color: #fff; margin-bottom: 12px; font-size: 15px; }
.footer-col p { font-size: 13px; margin-bottom: 6px; cursor: pointer; }
.footer-col p:hover { color: #409EFF; }
.footer-copyright { text-align: center; margin-top: 24px; font-size: 12px; color: #7F8C8D; }
</style>
