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
        this.categories = (res.data || []).filter(c => c.navStatus === 1)
      } catch (e) { console.warn('加载分类失败', e) }
    },
    handleSelect(index) {
      this.activeIndex = index
      this.$router.push({ name: 'Category', params: { id: index } })
    }
  }
}
</script>

<style scoped>
.category-sidebar { width: 220px; background: #fff; border-right: 1px solid #EBEEF5; min-height: 400px; }
.sidebar-title { padding: 16px; font-size: 15px; font-weight: 600; background: #F5F7FA; border-bottom: 1px solid #EBEEF5; }
</style>
