<template>
  <div class="pay-page">
    <h2>订单确认</h2>
    <el-card v-if="order.id">
      <div class="pay-info">
        <div v-for="item in (order.orderItemList || [])" :key="item.id" class="pay-item">
          <el-image :src="item.productPic" fit="cover" style="width:80px;height:80px">
            <div slot="error" class="img-placeholder"><i class="el-icon-picture"></i></div>
          </el-image>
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
    <el-empty v-else description="订单不存在" />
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
        if (res.data && res.data.form) {
          document.write(res.data.form)
        } else {
          this.$message.success('支付成功！')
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
.pay-method h3 { margin-bottom: 12px; }
.img-placeholder { display: flex; align-items: center; justify-content: center; width: 80px; height: 80px; background: #F5F7FA; color: #C0C4CC; }
</style>
