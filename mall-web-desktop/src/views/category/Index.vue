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
      <!-- 按一级分类 + 二级分类分组 -->
      <section v-for="group in categoryGroups" :key="group.id" :id="'cat-' + group.id" class="category-group">
        <h2 class="group-title">{{ group.name }}</h2>
        <!-- 二级分类 -->
        <div v-for="sub in group.subCategories" :key="sub.id" :id="'subcat-' + sub.id" class="sub-category">
          <h3 class="sub-title">{{ sub.name }}</h3>
          <el-row :gutter="16">
            <el-col :span="6" v-for="p in sub.products" :key="p.id" style="margin-bottom:16px">
              <ProductCard :product="p" />
            </el-col>
          </el-row>
          <div v-if="sub.products.length === 0" style="color:#909399;padding:10px 0">暂无商品</div>
        </div>
        <div v-if="group.subCategories.length === 0" style="color:#909399;padding:20px 0">暂无商品</div>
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
      for (var i = 0; i < this.categoryGroups.length; i++) {
        var subs = this.categoryGroups[i].subCategories
        for (var j = 0; j < subs.length; j++) {
          if (subs[j].products.length > 0) return false
        }
      }
      return true
    }
  },
  mounted() {
    var self = this
    this.fetchAll().then(function() {
      var target = self.$route.query.scrollTo
      if (target) {
        self.$nextTick(function() { self.scrollToCategory(target) })
      }
    })
    this.$root.$on('category-scroll-to', function(catId) { self.scrollToCategory(catId) })
  },
  watch: {
    '$route.query.scrollTo': function(val) {
      if (val) this.scrollToCategory(val)
    }
  },
  beforeDestroy() {
    this.$root.$off('category-scroll-to')
  },
  methods: {
    scrollToCategory(catId) {
      var el = document.getElementById('cat-' + catId) || document.getElementById('subcat-' + catId)
      if (el) {
        el.scrollIntoView({ behavior: 'smooth', block: 'start' })
      }
    },
    async fetchAll() {
      this.loading = true
      try {
        var catRes = await getCategoryList()
        var prodParams = { pageNum: 1, pageSize: 100, sort: this.sortType }
        var q = this.$route.query || {}
        if (q.keyword) { prodParams.keyword = q.keyword }
        if (q.brandId) { prodParams.brandId = q.brandId }
        if (q.productCategoryId) { prodParams.productCategoryId = q.productCategoryId }
        var prodRes = await getProductList(prodParams)

        var categories = catRes.data || []
        var products = (prodRes.data && prodRes.data.list) || []

        // 构建分类索引：id → { name, parentId }
        var catIndex = {}
        for (var ci = 0; ci < categories.length; ci++) {
          var root = categories[ci]
          catIndex[root.id] = { id: root.id, name: root.name, parentId: null }
          var children = root.children || []
          for (var cj = 0; cj < children.length; cj++) {
            var child = children[cj]
            catIndex[child.id] = { id: child.id, name: child.name, parentId: root.id }
          }
        }

        // 按一级分类 → 二级分类 → 商品 三级分组
        var groups = {}
        for (var ri = 0; ri < categories.length; ri++) {
          var rcat = categories[ri]
          if (rcat.navStatus !== 1) continue
          var subList = []
          var rchildren = rcat.children || []
          for (var rj = 0; rj < rchildren.length; rj++) {
            subList.push({ id: rchildren[rj].id, name: rchildren[rj].name, products: [] })
          }
          groups[rcat.id] = { id: rcat.id, name: rcat.name, subCategories: subList }
        }

        for (var pi = 0; pi < products.length; pi++) {
          var p = products[pi]
          var cat = catIndex[p.productCategoryId]
          if (!cat) continue
          var subId = cat.parentId ? cat.id : null
          var rootId = cat.parentId || cat.id
          var group = groups[rootId]
          if (!group) continue
          if (subId) {
            for (var si = 0; si < group.subCategories.length; si++) {
              if (group.subCategories[si].id === subId) {
                group.subCategories[si].products.push(p)
                break
              }
            }
          } else if (group.subCategories.length > 0) {
            group.subCategories[0].products.push(p)
          }
        }

        var result = []
        for (var gk in groups) {
          if (!Object.prototype.hasOwnProperty.call(groups, gk)) continue
          var g = groups[gk]
          var filtered = []
          for (var fi = 0; fi < g.subCategories.length; fi++) {
            if (g.subCategories[fi].products.length > 0) {
              filtered.push(g.subCategories[fi])
            }
          }
          if (filtered.length > 0) {
            g.subCategories = filtered
            result.push(g)
          }
        }
        this.categoryGroups = result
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
.sub-category { margin-bottom: 20px; }
.sub-title {
  font-size: 15px; font-weight: 500; color: #606266; margin-bottom: 12px;
  padding: 6px 12px; background: #F5F7FA; border-radius: 4px;
}
</style>
