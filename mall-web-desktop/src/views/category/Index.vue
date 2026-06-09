<template>
  <div class="category-page">
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item>全部分类</el-breadcrumb-item>
    </el-breadcrumb>

    <div class="sort-bar">
      <el-radio-group v-model="sortType" size="small" @change="handleSort">
        <el-radio-button label="0">综合</el-radio-button>
        <el-radio-button label="1">销量</el-radio-button>
        <el-radio-button label="2">价格</el-radio-button>
        <el-radio-button label="3">最新</el-radio-button>
      </el-radio-group>
    </div>

    <div v-loading="loading">
      <!-- 按一级分类分组 -->
      <section v-for="group in categoryGroups" :key="group.id" class="category-group">
        <h2 class="group-title">{{ group.name }}</h2>
        <el-row :gutter="16">
          <el-col :span="6" v-for="p in group.products" :key="p.id" style="margin-bottom:16px">
            <ProductCard :product="p" />
          </el-col>
        </el-row>
        <div v-if="group.products.length === 0" style="color:#909399;padding:20px 0">暂无商品</div>
      </section>
    </div>

    <el-empty v-if="!loading && allEmpty" description="暂无商品" />
  </div>
</template>

<script>
import ProductCard from '@/components/ProductCard.vue'
import { getProductList, getCategoryList } from '@/api/product'

export default {
  name: 'CategoryPage',
  components: { ProductCard },
  data() {
    return {
      categoryGroups: [],
      sortType: '0',
      loading: false
    }
  },
  computed: {
    allEmpty() {
      return this.categoryGroups.every(function(g) { return g.products.length === 0 })
    }
  },
  mounted() { this.fetchAll() },
  methods: {
    async fetchAll() {
      this.loading = true
      try {
        // 并行获取分类树和所有商品
        var catRes = await getCategoryList()
        var prodParams = { pageNum: 1, pageSize: 100, sort: this.sortType }
        var q = this.$route.query
        if (q.keyword) prodParams.keyword = q.keyword
        if (q.brandId) prodParams.brandId = q.brandId
        if (q.productCategoryId) prodParams.productCategoryId = q.productCategoryId
        var prodRes = await getProductList(prodParams)

        var categories = catRes.data || []
        var products = (prodRes.data && prodRes.data.list) || []

        // 构建分类树：childId → rootCategory
        var childToRoot = {}
        categories.forEach(function(root) {
          (root.children || []).forEach(function(child) {
            childToRoot[child.id] = { id: root.id, name: root.name }
          })
          // 一级分类自身也算
          childToRoot[root.id] = { id: root.id, name: root.name }
        })

        // 按一级分类分组商品
        var groups = {}
        categories.filter(function(c) { return c.navStatus === 1 }).forEach(function(c) {
          groups[c.id] = { id: c.id, name: c.name, products: [] }
        })

        products.forEach(function(p) {
          var root = childToRoot[p.productCategoryId]
          if (root && groups[root.id]) {
            groups[root.id].products.push(p)
          }
        })

        this.categoryGroups = Object.values(groups)
      } catch (e) {
        console.warn('加载分类数据失败', e)
      }
      this.loading = false
    },
    handleSort() { this.fetchAll() }
  }
}
</script>

<style scoped>
.category-page { max-width: 1200px; margin: 0 auto; padding: 20px; }
.sort-bar { margin: 16px 0 20px; }
.category-group { margin-bottom: 40px; }
.group-title {
  font-size: 20px; font-weight: 600; margin-bottom: 16px;
  padding-left: 12px; border-left: 4px solid #409EFF;
}
</style>
