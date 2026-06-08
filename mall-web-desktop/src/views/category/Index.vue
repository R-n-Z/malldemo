<template>
  <div class="category-page">
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item v-if="categoryName">{{ categoryName }}</el-breadcrumb-item>
    </el-breadcrumb>

    <div class="sort-bar">
      <el-radio-group v-model="sortType" size="small" @change="handleSort">
        <el-radio-button label="0">综合</el-radio-button>
        <el-radio-button label="1">销量</el-radio-button>
        <el-radio-button label="2">价格</el-radio-button>
        <el-radio-button label="3">最新</el-radio-button>
      </el-radio-group>
    </div>

    <el-row :gutter="16">
      <el-col :span="6" v-for="p in productList" :key="p.id" style="margin-bottom:16px">
        <ProductCard :product="p" />
      </el-col>
    </el-row>

    <el-empty v-if="!loading && productList.length === 0" description="暂无商品" />

    <div class="pagination-wrap" v-if="total > pageSize">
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
      productList: [], total: 0, pageNum: 1, pageSize: 20,
      sortType: '0', categoryName: '', loading: false
    }
  },
  watch: { '$route': 'resetAndFetch' },
  mounted() { this.fetchList() },
  methods: {
    resetAndFetch() {
      this.pageNum = 1
      this.fetchList()
    },
    async fetchList() {
      this.loading = true
      try {
        const params = { pageNum: this.pageNum, pageSize: this.pageSize, sort: this.sortType }
        if (this.$route.params.id) params.categoryId = this.$route.params.id
        if (this.$route.query.keyword) params.keyword = this.$route.query.keyword
        if (this.$route.query.brandId) params.brandId = this.$route.query.brandId
        const res = await getProductList(params)
        const d = res.data || {}
        this.productList = d.list || []
        this.total = d.total || 0
      } catch (e) { console.warn('加载商品列表失败', e) }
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
