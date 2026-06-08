<template>
  <div class="pay-page">
    <h2>订单确认</h2>
    <el-card v-if="order.id" v-loading="loading">
      <div class="pay-info">
        <div v-for="item in (order.orderItemList || [])" :key="item.id" class="pay-item">
          <el-image :src="item.productPic" fit="cover" style="width:80px;height:80px">
            <div slot="error" class="img-placeholder"><i class="el-icon-picture"></i></div>
          </el-image>
          <span class="pay-item-name">{{ item.productName }}</span>
          <span>x{{ item.productQuantity }}</span>
          <span class="pay-item-price">¥{{ (Number(item.productPrice || 0) * Number(item.productQuantity || 1)).toFixed(2) }}</span>
        </div>
      </div>

      <el-divider />

      <el-descriptions :column="1" border>
        <el-descriptions-item label="订单号">{{ order.orderSn || order.id }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ order.receiverName }} {{ order.receiverPhone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址">{{ order.receiverProvince }}{{ order.receiverCity }}{{ order.receiverRegion }} {{ order.receiverDetailAddress }}</el-descriptions-item>
        <el-descriptions-item label="商品总额">¥{{ Number(order.totalAmount || 0).toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="优惠金额">-¥{{ Number(order.promotionAmount || 0).toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="应付金额">
          <b class="price-red">¥{{ Number(order.payAmount || order.totalAmount || 0).toFixed(2) }}</b>
        </el-descriptions-item>
      </el-descriptions>

      <div class="pay-method">
        <h3>选择支付方式</h3>
        <el-radio-group v-model="payMethod" size="medium">
          <el-radio-button label="1">支付宝</el-radio-button>
          <el-radio-button label="2">微信支付</el-radio-button>
        </el-radio-group>
      </div>

      <div class="pay-actions">
        <el-button @click="$router.back()">返回</el-button>
        <el-button type="primary" size="large" @click="doPay" :loading="paying">
          <i class="el-icon-check"></i> 确认支付 ¥{{ Number(order.payAmount || order.totalAmount || 0).toFixed(2) }}
        </el-button>
      </div>
    </el-card>
    <el-empty v-else description="订单不存在" />
  </div>
</template>

<script>
import { getOrderDetail } from '@/api/order'
import request from '@/api/request'

export default {
  name: 'PayPage',
  data() {
    return { order: {}, payMethod: '1', paying: false, loading: false }
  },
  mounted() { this.fetchOrder() },
  methods: {
    async fetchOrder() {
      this.loading = true
      try {
        var id = this.$route.params.orderId
        var res = await getOrderDetail(id)
        this.order = res.data || {}
      } catch (e) { console.warn('加载订单失败', e) }
      this.loading = false
    },
    async doPay() {
      this.paying = true
      try {
        // 直接调用 paySuccess 标记支付成功
        await request.post('/order/paySuccess?orderId=' + this.order.id + '&payType=' + this.payMethod)
        this.$message.success('支付成功！订单状态已更新为待发货')
        this.$router.push('/order')
      } catch (e) {
        this.$message.error('支付失败：' + (e.message || '网络错误'))
      }
      this.paying = false
    }
  }
}
</script>

<style scoped>
.pay-page { max-width: 800px; margin: 0 auto; padding: 20px; }
.pay-info { padding-bottom: 16px; }
.pay-item { display: flex; align-items: center; gap: 16px; padding: 8px 0; }
.pay-item-name { flex: 1; }
.pay-item-price { font-weight: 600; }
.price-red { color: #F56C6C; font-size: 20px; }
.pay-method { margin-top: 20px; }
.pay-method h3 { margin-bottom: 12px; }
.pay-actions { margin-top: 30px; display: flex; justify-content: space-between; }
.img-placeholder { display: flex; align-items: center; justify-content: center; width: 80px; height: 80px; background: #F5F7FA; color: #C0C4CC; }
</style>
