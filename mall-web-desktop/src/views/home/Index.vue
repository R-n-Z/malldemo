<template>
  <div class="home" v-loading="loading">
    <el-carousel height="400px" class="home-carousel">
      <el-carousel-item v-for="ad in advertiseList" :key="ad.id">
        <el-image :src="ad.pic" fit="cover" style="width:100%;height:100%" @click="navToAd(ad)" />
      </el-carousel-item>
    </el-carousel>

    <div class="home-content">
      <section class="home-section" v-if="hotProducts.length">
        <h2 class="section-title">限时特惠</h2>
        <el-row :gutter="20">
          <el-col :span="6" v-for="p in hotProducts" :key="p.id">
            <ProductCard :product="p" />
          </el-col>
        </el-row>
      </section>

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

      <section class="home-section" v-if="guessList.length">
        <h2 class="section-title">猜你喜欢</h2>
        <el-row :gutter="20">
          <el-col :span="6" v-for="p in guessList" :key="p.id">
            <ProductCard :product="p" />
          </el-col>
        </el-row>
      </section>
      <el-empty v-if="!loading && allEmpty" description="暂无内容，请稍后重试" :image-size="100" />
    </div>
  </div>
</template>

<script>
import ProductCard from '@/components/ProductCard.vue'
import { getHomeData } from '@/api/home'

export default {
  name: 'Home',
  components: { ProductCard },
  data() {
    return { advertiseList: [], hotProducts: [], brandList: [], guessList: [], loading: false }
  },
  mounted() { this.fetchData() },
  computed: {
    allEmpty() { return !this.advertiseList.length && !this.hotProducts.length && !this.brandList.length && !this.guessList.length }
  },
  methods: {
    async fetchData() {
      this.loading = true
      try {
        const res = await getHomeData()
        if (res.data) {
          this.advertiseList = res.data.advertiseList || []
          this.hotProducts = res.data.hotProductList || []
          this.brandList = res.data.brandList || []
          this.guessList = res.data.newProductList || []
        }
      } catch (e) { console.warn('加载首页数据失败', e) }
      this.loading = false
    },
    navToAd(ad) { if (ad.url) this.$router.push(ad.url) },
    navToBrand(b) { this.$router.push({ name: 'Category', query: { brandId: b.id } }) }
  }
}
</script>

<style scoped>
.home { padding-bottom: 40px; }
.home-carousel { margin-bottom: 30px; }
.home-content { max-width: 1200px; margin: 0 auto; padding: 0 20px; }
.home-section { margin-bottom: 40px; }
.section-title { font-size: 20px; font-weight: 600; margin-bottom: 16px; padding-left: 10px; border-left: 4px solid #409EFF; }
.brand-card { background: #fff; padding: 20px; text-align: center; cursor: pointer; border-radius: 4px; transition: box-shadow 0.2s; }
.brand-card:hover { box-shadow: 0 2px 12px rgba(0,0,0,0.1); }
.brand-card p { margin-top: 10px; font-size: 14px; font-weight: 500; }
</style>
