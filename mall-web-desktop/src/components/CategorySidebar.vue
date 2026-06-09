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
    return { categories: [], activeIndex: '' }
  },
  mounted() { this.fetchCategories() },
  methods: {
    async fetchCategories() {
      try {
        const res = await request.get('/product/categoryTreeList')
        var all = res.data || []
        var filtered = []
        for (var i = 0; i < all.length; i++) {
          if (all[i].navStatus === 1) filtered.push(all[i])
        }
        this.categories = filtered
      } catch (e) { console.warn('加载分类失败', e) }
    },
    handleSelect(index) {
      this.activeIndex = index
      // 如果在分类页 → 事件滚动；如果不在 → 路由跳转
      if (this.$route.name === 'Category') {
        this.$root.$emit('category-scroll-to', index)
      } else {
        this.$router.push({ name: 'Category', query: { scrollTo: index } })
      }
    }
  }
}
</script>

<style scoped>
.category-sidebar {
  width: 220px; min-width: 220px; background: #fff; border-right: 1px solid #EBEEF5; min-height: 400px;
  position: sticky; top: 60px; align-self: flex-start; max-height: calc(100vh - 60px); overflow-y: auto;
}
.sidebar-title { padding: 16px; font-size: 15px; font-weight: 600; background: #F5F7FA; border-bottom: 1px solid #EBEEF5; }
</style>
