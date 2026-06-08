<template>
  <div class="product-detail" v-loading="loading">
    <el-breadcrumb separator="/" style="margin-bottom:20px">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item :to="{ path: '/category' }">{{ product.categoryName || '商品' }}</el-breadcrumb-item>
      <el-breadcrumb-item>{{ product.name }}</el-breadcrumb-item>
    </el-breadcrumb>

    <div class="detail-top" v-if="product.id">
      <div class="detail-gallery">
        <el-image :src="currentPic || product.pic" fit="cover" style="width:100%;height:400px">
          <div slot="error" class="image-placeholder">
            <i class="el-icon-picture-outline" style="font-size:48px;color:#C0C4CC"></i>
          </div>
        </el-image>
        <div class="thumb-list" v-if="pics.length > 1">
          <img v-for="(pic, idx) in pics" :key="idx" :src="pic"
            :class="{ active: pic === currentPic }" @click="currentPic = pic" />
        </div>
      </div>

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
          <el-button icon="el-icon-service" circle @click="openChat" class="chat-entry-btn" title="咨询客服"></el-button>
        </div>
      </div>
    </div>
    <el-empty v-else description="商品不存在" />

    <!-- 客服聊天（始终挂载，产品按钮通过 ref 触发） -->
    <ChatWidget
      ref="chatWidget"
      :productId="product.id"
      :productName="product.name"
      :productPic="product.pic"
    />
  </div>
</template>

<script>
import { getProductDetail } from '@/api/product'
import { mapActions } from 'vuex'
import request from '@/api/request'
import ChatWidget from '@/components/ChatWidget'

export default {
  name: 'ProductDetail',
  components: { ChatWidget },
  data() {
    return {
      product: {}, pics: [], currentPic: '', quantity: 1, loading: false,
      skuStockList: []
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
        this.product = (res.data && res.data.product) || {}
        this.skuStockList = (res.data && res.data.skuStockList) || []
        this.pics = this.product.albumPics ? this.product.albumPics.split(',') : []
        this.currentPic = this.pics[0] || this.product.pic || ''
      } catch (e) { console.warn('加载商品详情失败', e) }
      this.loading = false
    },
    /** 获取当前选中（或首个可用）SKU */
    getActiveSku() {
      if (this.skuStockList.length > 0) return this.skuStockList[0]
      return null
    },
    addToCart() {
      if (!this.product.id) return
      const sku = this.getActiveSku()
      this.addItem({ productId: this.product.id, skuId: sku ? sku.id : null, quantity: this.quantity })
      this.$message.success('已加入购物车')
    },
    async buyNow() {
      if (!this.product.id) return
      try {
        const token = this.$store.state.user.token
        if (!token) {
          this.$message.warning('请先登录')
          this.$router.push('/login')
          return
        }
        // 1. 获取默认收货地址
        const addrRes = await request.get('/member/address/list')
        const addresses = (addrRes.data) || []
        const defaultAddr = addresses.find(a => a.defaultStatus === 1) || addresses[0]
        if (!defaultAddr) {
          this.$message.warning('请先在个人中心添加收货地址')
          return
        }
        // 2. 加入购物车（附带 SKU）
        const sku = this.getActiveSku()
        await request.post('/cart/add', {
          productId: this.product.id,
          productSkuId: sku ? sku.id : null,
          quantity: this.quantity
        })
        // 3. 获取购物车列表，取最新加入的一项
        const cartRes = await request.get('/cart/list')
        const items = cartRes.data || []
        if (items.length === 0) {
          this.$message.error('加购失败，请重试')
          return
        }
        const cartId = items[items.length - 1].id
        // 4. 直接生成订单
        const orderRes = await request.post('/order/generateOrder', {
          memberReceiveAddressId: defaultAddr.id,
          payType: 1,
          cartIds: [cartId],
          useIntegration: 0
        })
        const orderId = orderRes.data && orderRes.data.order && orderRes.data.order.id
        if (orderId) {
          this.$router.push('/pay/' + orderId)
        } else {
          this.$message.error('下单失败，请重试')
        }
      } catch (e) {
        console.error('下单失败:', e)
        var msg = '下单失败'
        if (e.response && e.response.status === 401) msg = '请先登录'
        else if (e.message) msg = e.message
        this.$message.error(msg)
        if (e.response && e.response.status === 401) this.$router.push('/login')
      }
    },
    openChat() {
      if (!this.$store.state.user.token) {
        this.$message.warning('请先登录')
        this.$router.push('/login')
        return
      }
      const widget = this.$refs.chatWidget
      if (widget && widget.toggleChat) {
        widget.toggleChat()
      }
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
.image-placeholder { display: flex; align-items: center; justify-content: center; height: 100%; background: #F5F7FA; }
.detail-info { flex: 1; }
.product-title { font-size: 20px; font-weight: 600; margin-bottom: 8px; }
.product-subtitle { color: #909399; font-size: 14px; margin-bottom: 16px; }
.product-price-box { background: #FEF0F0; padding: 16px; margin-bottom: 16px; border-radius: 4px; }
.price-label { font-size: 14px; color: #909399; margin-right: 12px; }
.price-value { font-size: 28px; color: #F56C6C; font-weight: 700; }
.product-meta { display: flex; gap: 20px; margin-bottom: 20px; color: #606266; font-size: 13px; }
.product-actions { display: flex; gap: 12px; align-items: center; }
.chat-entry-btn { width: 36px; height: 36px; padding: 0; font-size: 18px; color: #409EFF; border-color: #409EFF; }
</style>
